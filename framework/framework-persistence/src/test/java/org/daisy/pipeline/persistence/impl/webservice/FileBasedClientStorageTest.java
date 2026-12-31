package org.daisy.pipeline.persistence.impl.webservice;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Iterator;

import org.daisy.common.priority.Priority;
import org.daisy.pipeline.clients.Client;
import org.daisy.pipeline.clients.Client.Role;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.google.common.base.Optional;

public class FileBasedClientStorageTest {

	@Rule
	public TemporaryFolder tempDir = new TemporaryFolder();

	private File storageFile;
	private FileBasedClientStorage storage;
	private final String secret = "secret";
	private final String contact = "name@server.com";

	@Before
	public void setUp() {
		storageFile = new File(tempDir.getRoot(), "clients.conf");
		storage = new FileBasedClientStorage(storageFile);
	}

	@Test
	public void listEmpty() {
		Assert.assertEquals(0, storage.getAll().size());
	}

	@Test
	public void listAll() {
		storage.addClient("id1", secret, Role.ADMIN, contact, Priority.HIGH);
		storage.addClient("id2", secret, Role.ADMIN, contact, Priority.HIGH);
		Assert.assertEquals(2, storage.getAll().size());
	}

	@Test
	public void listDoesNotContainDefault() {
		storage.defaultClient();
		Assert.assertEquals(0, storage.getAll().size());
	}

	@Test
	public void getClient() {
		storage.addClient("cli", secret, Role.ADMIN, contact, Priority.HIGH);
		Client c = storage.get("cli").get();
		Assert.assertEquals("cli", c.getId());
		Assert.assertEquals(secret, c.getSecret());
		Assert.assertEquals(contact, c.getContactInfo());
		Assert.assertEquals(Role.ADMIN, c.getRole());
		Assert.assertEquals(Priority.HIGH, c.getPriority());
	}

	@Test
	public void getNull() {
		Assert.assertFalse(storage.get(null).isPresent());
	}

	@Test
	public void getNonExisting() {
		Assert.assertFalse(storage.get("nope").isPresent());
	}

	@Test
	public void getDefault() {
		Optional<Client> c = storage.get(Client.DEFAULT_ADMIN.getId());
		Assert.assertTrue(c.isPresent());
		Assert.assertEquals(Client.DEFAULT_ADMIN.getId(), c.get().getId());
	}

	@Test
	public void delete() {
		storage.addClient("cli", secret, Role.ADMIN, contact, Priority.HIGH);
		Assert.assertTrue(storage.delete("cli"));
		Assert.assertFalse(storage.get("cli").isPresent());
	}

	@Test
	public void deleteNonExisting() {
		Assert.assertFalse(storage.delete("nope"));
	}

	@Test
	public void deleteNull() {
		Assert.assertFalse(storage.delete(null));
	}

	@Test
	public void deleteDefault() {
		Assert.assertFalse(storage.delete(Client.DEFAULT_ADMIN.getId()));
	}

	@Test
	public void addAndDelete() {
		Optional<Client> client = storage.addClient("my-client", "my-secret", Role.CLIENTAPP, "me@daisy.org");
		Assert.assertTrue(client.isPresent());
		Assert.assertEquals("my-client", client.get().getId());
		Iterator<? extends Client> allClients = storage.getAll().iterator();
		Assert.assertTrue(allClients.hasNext());
		Assert.assertEquals("my-client", allClients.next().getId());
		Assert.assertFalse(allClients.hasNext());
		Assert.assertTrue(storage.delete("my-client"));
		Assert.assertTrue(storage.getAll().isEmpty());
	}

	@Test
	public void update() {
		storage.addClient("cli", secret, Role.ADMIN, contact, Priority.HIGH);
		Optional<Client> c = storage.update("cli", "newSecret", Role.CLIENTAPP, "other@x.com", Priority.LOW);
		Assert.assertTrue(c.isPresent());
		Assert.assertEquals("newSecret", c.get().getSecret());
		Assert.assertEquals("other@x.com", c.get().getContactInfo());
		Assert.assertEquals(Role.CLIENTAPP, c.get().getRole());
		Assert.assertEquals(Priority.LOW, c.get().getPriority());
	}

	@Test
	public void updateNonExisting() {
		Assert.assertFalse(storage.update("nope", secret, Role.ADMIN, contact, Priority.HIGH).isPresent());
	}

	@Test
	public void updateNull() {
		Assert.assertFalse(storage.update(null, secret, Role.ADMIN, contact, Priority.HIGH).isPresent());
	}

	@Test
	public void updateDefault() {
		Assert.assertFalse(storage.update(Client.DEFAULT_ADMIN.getId(), secret, Role.ADMIN, contact, Priority.HIGH).isPresent());
	}

	@Test(expected = IllegalArgumentException.class)
	public void addNullClient() {
		storage.addClient(null, secret, Role.ADMIN, contact, Priority.HIGH);
	}

	@Test
	public void addDuplicate() {
		storage.addClient("cli", secret, Role.ADMIN, contact, Priority.HIGH);
		Assert.assertFalse(storage.addClient("cli", secret, Role.ADMIN, contact, Priority.HIGH).isPresent());
	}

	@Test
	public void addDefaultId() {
		Assert.assertFalse(storage.addClient(Client.DEFAULT_ADMIN.getId(), secret, Role.ADMIN, contact, Priority.HIGH).isPresent());
	}

	@Test
	public void addClientDefaultPriority() {
		storage.addClient("cli", secret, Role.ADMIN, contact);
		Assert.assertEquals(Priority.MEDIUM, storage.get("cli").get().getPriority());
	}

	@Test
	public void defaultClient() {
		Client def = storage.defaultClient();
		Assert.assertEquals(Client.DEFAULT_ADMIN.getId(), def.getId());
	}

	@Test
	public void defaultClientCalledTwice() {
		Client first = storage.defaultClient();
		Client second = storage.defaultClient();
		Assert.assertSame(first, second);
	}

	// persistence tests
	// -----------------

	@Test
	public void persistenceRoundTrip() {
		storage.addClient("app1", "s3cret", Role.ADMIN, "admin@example.com", Priority.HIGH);
		storage.addClient("reader", "token123", Role.CLIENTAPP, "", Priority.MEDIUM);
		FileBasedClientStorage reloaded = new FileBasedClientStorage(storageFile);
		Assert.assertEquals(2, reloaded.getAll().size());
		Client c = reloaded.get("app1").get();
		Assert.assertEquals("s3cret", c.getSecret());
		Assert.assertEquals(Role.ADMIN, c.getRole());
		Assert.assertEquals("admin@example.com", c.getContactInfo());
		Assert.assertEquals(Priority.HIGH, c.getPriority());
	}

	@Test
	public void persistenceAfterDelete() {
		storage.addClient("a", secret, Role.ADMIN, contact, Priority.HIGH);
		storage.addClient("b", secret, Role.ADMIN, contact, Priority.HIGH);
		storage.delete("a");
		FileBasedClientStorage reloaded = new FileBasedClientStorage(storageFile);
		Assert.assertEquals(1, reloaded.getAll().size());
		Assert.assertFalse(reloaded.get("a").isPresent());
		Assert.assertTrue(reloaded.get("b").isPresent());
	}

	@Test
	public void persistenceAfterUpdate() {
		storage.addClient("cli", secret, Role.ADMIN, contact, Priority.HIGH);
		storage.update("cli", "newSecret", Role.CLIENTAPP, "new@x.com", Priority.LOW);
		FileBasedClientStorage reloaded = new FileBasedClientStorage(storageFile);
		Client c = reloaded.get("cli").get();
		Assert.assertEquals("newSecret", c.getSecret());
		Assert.assertEquals(Role.CLIENTAPP, c.getRole());
		Assert.assertEquals(Priority.LOW, c.getPriority());
	}

	@Test
	public void loadExistingFile() {
		File existing = new File("src/test/resources/data/clients.conf");
		FileBasedClientStorage loaded = new FileBasedClientStorage(existing);
		Optional<Client> client = loaded.get("my-client");
		Assert.assertTrue(client.isPresent());
		Assert.assertEquals("me@daisy.org", client.get().getContactInfo());
	}

	// INI format tests
	// ----------------

	@Test
	public void parseHandWrittenIni() throws IOException {
		try (BufferedWriter w = new BufferedWriter(new FileWriter(storageFile))) {
			w.write("# comment line\n");
			w.write("[myapp]\n");
			w.write("secret = abc123\n");
			w.write("role = ADMIN\n");
			w.write("contactInfo = me@example.com\n");
			w.write("priority = HIGH\n");
			w.write("\n");
			w.write("[other]\n");
			w.write("secret = xyz\n");
			w.write("role = CLIENTAPP\n");
		}
		FileBasedClientStorage loaded = new FileBasedClientStorage(storageFile);
		Assert.assertEquals(2, loaded.getAll().size());
		Client c = loaded.get("myapp").get();
		Assert.assertEquals("abc123", c.getSecret());
		Assert.assertEquals("me@example.com", c.getContactInfo());
		Client c2 = loaded.get("other").get();
		Assert.assertEquals(Role.CLIENTAPP, c2.getRole());
		Assert.assertEquals(Priority.MEDIUM, c2.getPriority());
	}

	@Test
	public void parseQuotedSectionName() throws IOException {
		try (BufferedWriter w = new BufferedWriter(new FileWriter(storageFile))) {
			w.write("['my[app]']\n");
			w.write("secret = test\n");
			w.write("role = ADMIN\n");
		}
		FileBasedClientStorage loaded = new FileBasedClientStorage(storageFile);
		Assert.assertTrue(loaded.get("my[app]").isPresent());
	}

	@Test
	public void parseQuotedValue() throws IOException {
		try (BufferedWriter w = new BufferedWriter(new FileWriter(storageFile))) {
			w.write("[cli]\n");
			w.write("secret = 'has = equals'\n");
			w.write("role = ADMIN\n");
		}
		FileBasedClientStorage loaded = new FileBasedClientStorage(storageFile);
		Assert.assertEquals("has = equals", loaded.get("cli").get().getSecret());
	}

	@Test
	public void missingFileIsEmpty() {
		File missing = new File(tempDir.getRoot(), "nope.conf");
		FileBasedClientStorage s = new FileBasedClientStorage(missing);
		Assert.assertEquals(0, s.getAll().size());
	}

	@Test
	public void invalidRoleDefaultsToClientApp() throws IOException {
		try (BufferedWriter w = new BufferedWriter(new FileWriter(storageFile))) {
			w.write("[cli]\n");
			w.write("secret = x\n");
			w.write("role = BOGUS\n");
		}
		FileBasedClientStorage loaded = new FileBasedClientStorage(storageFile);
		Assert.assertEquals(Role.CLIENTAPP, loaded.get("cli").get().getRole());
	}

	@Test
	public void invalidPriorityDefaultsToMedium() throws IOException {
		try (BufferedWriter w = new BufferedWriter(new FileWriter(storageFile))) {
			w.write("[cli]\n");
			w.write("secret = x\n");
			w.write("priority = BOGUS\n");
		}
		FileBasedClientStorage loaded = new FileBasedClientStorage(storageFile);
		Assert.assertEquals(Priority.MEDIUM, loaded.get("cli").get().getPriority());
	}
}
