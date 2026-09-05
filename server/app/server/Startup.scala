// ============================================================================
// Cold-start bootstrap — mirrors the Nuxt server/plugins/startup.ts: on server
// boot, ensure the schema exists and seed core data if the DB is empty.
// ============================================================================
package fulala.server

import javax.inject.{Inject, Singleton}
import play.api.inject.ApplicationLifecycle
import scala.concurrent.Future

@Singleton
class Startup @Inject()(db: Db, seed: Seed, lifecycle: ApplicationLifecycle):
  db.bootstrap()
  seed.seedIfEmpty()

  lifecycle.addStopHook { () =>
    Future.successful(())
  }
