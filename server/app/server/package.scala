// ============================================================================
// Schema + seed — faithful port of the Nuxt server/db. The full schema lives in
// Db.Schema; seed data in Seed.seedCoreData.
// ============================================================================
package fulala

package object server:
  // Schema is defined on Db as a constant for injection-free access.
  val Schema: String = SchemaDb.Schema
