// ============================================================================
// SQLite — connection + schema + migrate. Faithful port of the Nuxt db.ts:
// single-file, single-restaurant, WAL, incremental column migration.
// ============================================================================
package fulala.server

import java.io.File
import java.sql.{Connection, DriverManager}
import javax.inject.{Inject, Singleton}
import play.api.Environment

@Singleton
class Db @Inject()(env: Environment):
  Class.forName("org.sqlite.JDBC")
  private val dbFile = new File(env.rootPath, "data/fulala.db")
  dbFile.getParentFile.mkdirs()
  private val url = "jdbc:sqlite:" + dbFile.getAbsolutePath
  ConnectionManager.init(url)

  def conn: Connection = ConnectionManager.get(url)

  def run(sql: String): Unit =
    val c = conn
    // SQLite's Statement.execute() runs only the first statement; the schema
    // bundles many CREATE TABLEs in one string, so split on ';' and run each.
    sql.split(";").map(_.trim).filter(_.nonEmpty).foreach { stmt =>
      val st = c.createStatement()
      try st.execute(stmt) finally st.close()
    }

  /** Add a column if it doesn't exist (safe to run repeatedly). */
  private def ensureColumn(table: String, column: String, defn: String): Unit =
    val meta = conn.getMetaData.getColumns(null, null, table, column)
    if !meta.next() then
      conn.createStatement().execute(s"ALTER TABLE $table ADD COLUMN $column $defn")
    meta.close()

  // --- schema ---------------------------------------------------------------

  def bootstrap(): Unit =
    run("PRAGMA journal_mode = WAL")
    run("PRAGMA foreign_keys = ON")
    run(SchemaDb.Schema)
    migrate()

  private def migrate(): Unit =
    ensureColumn("menu_items", "nameGerman", "TEXT")
    ensureColumn("tv_screens", "season", "TEXT")
