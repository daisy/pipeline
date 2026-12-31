package org.daisy.pipeline.persistence.impl.webservice;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.daisy.common.priority.Priority;
import org.daisy.pipeline.clients.Client;
import org.daisy.pipeline.clients.Client.Role;
import org.daisy.pipeline.clients.ClientStorage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Optional;
import com.google.common.base.Preconditions;

/**
 * File-based client storage using an INI-style format.
 *
 * <p>Each client is a section whose header is the client ID. Single-quoted section names and values
 * are supported as a fallback for IDs or values containing special characters ({@code ]}, {@code
 * =}, {@code #}, quotes).</p>
 *
 * <pre>
 * [app1]
 * secret = s3cret
 * role = ADMIN
 * contactInfo = admin@example.com
 * priority = HIGH
 *
 * # a client ID that contains special characters
 * ['my[app]']
 * secret = 'value with = sign'
 * role = CLIENTAPP
 * priority = MEDIUM
 * </pre>
 *
 * <p>Stored at {@code ${org.daisy.pipeline.data}/clients.conf}.</p>
 */
public class FileBasedClientStorage implements ClientStorage {

	private static final Logger logger = LoggerFactory.getLogger(FileBasedClientStorage.class);

	private final File storageFile;
	private final Map<String,SimpleClient> clients;

	public FileBasedClientStorage(File storageFile) {
		this.storageFile = storageFile;
		this.clients = Collections.synchronizedMap(new LinkedHashMap<String,SimpleClient>());
		load();
	}

	@Override
	public List<? extends Client> getAll() {
		return Collections.unmodifiableList(new LinkedList<Client>(clients.values()));
	}

	@Override
	public Optional<Client> get(String id) {
		if (Client.DEFAULT_ADMIN.getId().equals(id))
			return Optional.of(Client.DEFAULT_ADMIN);
		Client c = clients.get(id);
		return Optional.fromNullable(c);
	}

	@Override
	public boolean delete(String id) {
		if (Client.DEFAULT_ADMIN.getId().equals(id))
			return false;
		if (clients.remove(id) != null) {
			save();
			return true;
		}
		return false;
	}

	@Override
	public Optional<Client> update(String id, String secret, Role role, String contactInfo, Priority priority) {
		if (Client.DEFAULT_ADMIN.getId().equals(id))
			return Optional.absent();
		SimpleClient existing = clients.get(id);
		if (existing == null)
			return Optional.absent();
		existing.setSecret(secret);
		existing.setRole(role);
		existing.setContactInfo(contactInfo);
		existing.setPriority(priority);
		save();
		return Optional.of((Client)existing);
	}

	@Override
	public Optional<Client> addClient(String id, String secret, Role role, String contactInfo, Priority priority) {
		Preconditions.checkArgument(id != null, "Client id can't be null");
		if (Client.DEFAULT_ADMIN.getId().equals(id) || clients.containsKey(id)) {
			logger.error(String.format("ID %s is already in use.", id));
			return Optional.absent();
		}
		SimpleClient client = new SimpleClient(id, secret, role, contactInfo, priority);
		clients.put(id, client);
		save();
		return Optional.of((Client)client);
	}

	@Override
	public Optional<Client> addClient(String id, String secret, Role role, String contactInfo) {
		return addClient(id, secret, role, contactInfo, Priority.MEDIUM);
	}

	@Override
	public Client defaultClient() {
		return Client.DEFAULT_ADMIN;
	}

	// -------------------
	// INI parsing/writing
	// -------------------

	private void load() {
		if (!storageFile.exists())
			return;
		try (BufferedReader reader = new BufferedReader(new FileReader(storageFile))) {
			String line;
			String currentId = null;
			Map<String,String> currentProps = null;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty() || line.charAt(0) == '#')
					continue;
				if (line.charAt(0) == '[') {
					if (currentId != null)
						addParsedClient(currentId, currentProps);
					currentId = parseSectionHeader(line);
					currentProps = new LinkedHashMap<>();
				} else if (currentId != null) {
					int eq = line.indexOf('=');
					if (eq > 0) {
						String key = line.substring(0, eq).trim();
						String value = unquote(line.substring(eq + 1).trim());
						currentProps.put(key, value);
					}
				}
			}
			if (currentId != null)
				addParsedClient(currentId, currentProps);
		} catch (IOException e) {
			logger.error("Failed to load clients from " + storageFile, e);
			return;
		}
		logger.debug("Loaded {} clients from {}", clients.size(), storageFile);
	}

	private static String parseSectionHeader(String line) {
		int close = line.lastIndexOf(']');
		if (close < 0)
			close = line.length();
		String name = line.substring(1, close).trim();
		if (name.length() >= 2
		    && ((name.charAt(0) == '\'' && name.charAt(name.length() - 1) == '\'')
		        || (name.charAt(0) == '"' && name.charAt(name.length() - 1) == '"')))
			name = name.substring(1, name.length() - 1);
		return name;
	}

	private static String unquote(String value) {
		if (value.length() >= 2
		    && ((value.charAt(0) == '\'' && value.charAt(value.length() - 1) == '\'')
		        || (value.charAt(0) == '"' && value.charAt(value.length() - 1) == '"')))
			return value.substring(1, value.length() - 1);
		return value;
	}

	private static boolean needsQuoting(String value) {
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			if (c == ']' || c == '=' || c == '#' || c == '\'' || c == '"')
				return true;
		}
		return false;
	}

	private void addParsedClient(String id, Map<String,String> props) {
		String secret = props.getOrDefault("secret", "");
		Role role;
		try {
			role = Role.valueOf(props.getOrDefault("role", "CLIENTAPP"));
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid role for client {}, defaulting to CLIENTAPP", id);
			role = Role.CLIENTAPP;
		}
		String contactInfo = props.getOrDefault("contactInfo", "");
		Priority priority;
		try {
			priority = Priority.valueOf(props.getOrDefault("priority", "MEDIUM"));
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid priority for client {}, defaulting to MEDIUM", id);
			priority = Priority.MEDIUM;
		}
		clients.put(id, new SimpleClient(id, secret, role, contactInfo, priority));
	}

	private void save() {
		storageFile.getParentFile().mkdirs();
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(storageFile))) {
			synchronized (clients) {
				boolean first = true;
				for (SimpleClient client : clients.values()) {
					if (!first)
						writer.newLine();
					first = false;
					String id = client.getId();
					if (needsQuoting(id))
						writer.write("['" + id + "']");
					else
						writer.write("[" + id + "]");
					writer.newLine();
					writeEntry(writer, "secret", client.getSecret());
					writeEntry(writer, "role", client.getRole().name());
					writeEntry(writer, "contactInfo", client.getContactInfo());
					writeEntry(writer, "priority", client.getPriority().name());
				}
			}
		} catch (IOException e) {
			logger.error("Failed to save clients to " + storageFile, e);
		}
	}

	private static void writeEntry(BufferedWriter writer, String key, String value) throws IOException {
		if (needsQuoting(value))
			writer.write(key + " = '" + value + "'");
		else
			writer.write(key + " = " + value);
		writer.newLine();
	}

	// does the same as VolatileClient (which is not accessible outside webservice)
	private static class SimpleClient implements Client {

		private String id;
		private String secret;
		private Role role;
		private String contactInfo;
		private Priority priority;

		private SimpleClient(String id, String secret, Role role, String contactInfo, Priority priority) {
			this.id = id;
			this.secret = secret;
			this.role = role;
			this.contactInfo = contactInfo;
			this.priority = priority;
		}

		@Override public String getId() { return id; }
		@Override public String getSecret() { return secret; }
		@Override public Role getRole() { return role; }
		@Override public String getContactInfo() { return contactInfo; }
		@Override public Priority getPriority() { return priority; }

		private void setSecret(String secret) { this.secret = secret; }
		private void setRole(Role role) { this.role = role; }
		private void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
		private void setPriority(Priority priority) { this.priority = priority; }

		@Override
		public String toString() {
			return "Client [id=" + id + "; role=" + role + "]";
		}
	}
}
