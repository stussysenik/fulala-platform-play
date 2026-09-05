// ============================================================================
// Guice module — binds the cold-start bootstrap (DB schema + seed) so Play
// runs it on application startup, mirroring Nuxt server/plugins/startup.ts.
// ============================================================================
package fulala.server

import com.google.inject.AbstractModule

class StartupModule extends AbstractModule:
  override def configure(): Unit =
    bind(classOf[Startup]).asEagerSingleton()
