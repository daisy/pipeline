package org.daisy.pipeline.script;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import static java.util.concurrent.TimeUnit.SECONDS;
import java.util.List;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;

import org.daisy.common.spi.ServiceLoader;
import org.daisy.pipeline.script.impl.StaxXProcScriptParser;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps track of the scripts defined by the loaded modules.
 */
@Component(
	name = "script-registry",
	service = { ScriptRegistry.class }
)
public class ScriptRegistry {

	private static final Logger logger = LoggerFactory.getLogger(ScriptRegistry.class);

	private final boolean dynamic;
	private Iterable<ScriptService<?>> staticScripts = null;
	private final ConcurrentMap<String,ScriptService<?>> scripts = new ConcurrentHashMap<>();
	private final AtomicReference<Future<Boolean>> updated = new AtomicReference<>();

	public ScriptRegistry() {
		this(false);
	}

	/**
	 * @param dynamic Whether the list of scripts is dynamic (recomputed every time) or not.
	 */
	protected ScriptRegistry(boolean dynamic) {
		this.dynamic = dynamic;
	}

	private synchronized Future<Boolean> update() {
		return updated.updateAndGet(
			prev -> {
				if (prev != null && (!dynamic || !prev.isDone()))
					return prev;
				if (dynamic)
					scripts.clear();
				if (prev == null || dynamic) {
					synchronized (this) {
						// even if the list of scripts is dynamic, there is a static part that is never recomputed
						if (staticScripts == null)
							staticScripts = ImmutableList.copyOf(getStaticScripts());
					}
					for (ScriptService<?> script : staticScripts)
						registerScript(script);
				}
				List<ScriptServiceProvider> nextScriptProviders = Lists.newArrayList(getScriptProviders());
				if (nextScriptProviders.size() == 0)
					return CompletableFuture.completedFuture(true);
				else {
					CompletableFuture<Boolean> updated = new CompletableFuture<>();
					// handle the case where ScriptRegistry.getScript() is called from
					// ScriptServiceProvider.getScripts() or from the returned Iterable/Iterator, by running
					// the ScriptServiceProvider.getScripts() asynchronously
					CompletionService<Boolean> threadPool = new ExecutorCompletionService(
							Executors.newFixedThreadPool(nextScriptProviders.size()));
					AtomicInteger remaining = new AtomicInteger(nextScriptProviders.size());
					for (ScriptServiceProvider provider : nextScriptProviders)
						threadPool.submit(
								() -> {
									if (updated.isCancelled())
										return;
									for (ScriptService<?> script : provider.getScripts())
										if (updated.isCancelled())
											return;
										else
											registerScript(script);
									if (remaining.decrementAndGet() == 0)
										updated.complete(true);
									return;
								},
								true);
					return updated;
				}
			}
		);
	}

	/**
	 * Get all the scripts.
	 */
	public Iterable<ScriptService<?>> getScripts() {
		Future<Boolean> updated = update();
		try {
			updated.get(10, SECONDS); // always returns true
		} catch (InterruptedException e) {
			// not likely to happen, but if for some reason next() was
			// interrupted while waiting for ScriptServiceProvider.getScripts()
			// to finish, restore the interrupt status and abort the iteration
			Thread.currentThread().interrupt();
			updated.cancel(false);
		} catch (TimeoutException e) {
			// either script providers are waiting for each other (deadlock), or take
			// too long to provide the scripts
			updated.cancel(false);
		} catch (CancellationException e) {
		} catch (ExecutionException e) {
			throw new RuntimeException(e); // should not happen
		}
		return ImmutableList.copyOf(scripts.values());
	}

	/**
	 * Get the script looking it up by its ID
	 */
	// note that this method may be called from ScriptServiceProvider.getScripts(), from one of
	// the threads created in update()
	public ScriptService<?> getScript(String name) {
		ScriptService<?> script = scripts.get(name);
		if (script != null)
			return script;
		Future<Boolean> updated = update();
		do {
			script = scripts.get(name);
			if (script != null)
				return script;
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				updated.cancel(false);
				break;
			}
		} while (!(updated.isDone() || updated.isCancelled()));
		// try one last time just in case registerScript() was called from another thread at a
		// bad time
		script = scripts.get(name);
		if (script == null)
			logger.warn("Script {} does not exist", name);
		return script;
	}

	private void registerScript(ScriptService<?> script) {
		scripts.computeIfAbsent(
			script.getId(),
			id -> {
				logger.debug("Registering script {}", id);
				if (script instanceof XProcScriptService) {
					if (parser == null)
						throw new IllegalStateException("no StaxXProcScriptParser set");
					((XProcScriptService) script).setParser(parser);
				}
				return script;
			}
		);
	}

	protected Iterable<ScriptService<?>> getStaticScripts() {
		return SPIHelper.getScripts();
	}

	protected Iterable<ScriptServiceProvider> getScriptProviders() {
		return SPIHelper.getScriptProviders();
	}

	/**
	 * The parser to load {@link Script} objects from XProc files.
	 */
	private StaxXProcScriptParser parser;

	@Reference(
		name = "script-parser",
		unbind = "-",
		service = StaxXProcScriptParser.class,
		cardinality = ReferenceCardinality.MANDATORY,
		policy = ReferencePolicy.STATIC
	)
	protected void setParser(StaxXProcScriptParser parser) {
		this.parser = parser;
	}

	// static nested class in order to delay class loading
	private static abstract class SPIHelper {
		static Iterable<ScriptService<?>> getScripts() {
			return Iterables.concat(
				(Iterable<ScriptService<?>>)(Iterable)ServiceLoader.load(ScriptService.class),
				// FIXME: the reason for this second iterator is that most XProc scripts currently
				// implement the XProcScriptService, but not ScriptService. In case there are
				// scripts that implement both, they will be registered (and created?) twice, but
				// will only end up in the map once.
				ServiceLoader.load(XProcScriptService.class)
			);
		}
		static Iterable<ScriptServiceProvider> getScriptProviders() {
			return ServiceLoader.load(ScriptServiceProvider.class);
		}
	}
}
