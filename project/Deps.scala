// ============================================================================
// Dependency versions — single source of truth, shared by all sbt projects.
// Lives in project/ so it's compiled before build.sbt is evaluated (no
// forward-reference issues).
// ============================================================================
object Deps {
  val upickle    = "4.1.0"   // JSON, cross-compiled (shared)
  val laminar    = "17.2.1"  // reactive UI (client JS)
  val waypoint   = "9.0.0"   // client router (client JS)
  val sqliteJdbc = "3.46.1.0"
  val jbcrypt    = "0.4"
}
