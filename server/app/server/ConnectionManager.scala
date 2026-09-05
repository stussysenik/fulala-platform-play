// ============================================================================
// Tiny connection manager — one Connection per SQLite URL. SQLite is
// single-writer, so a lone connection per DB is correct (no pool needed).
// ============================================================================
package fulala.server

import java.sql.Connection

object ConnectionManager:
  private val connections = scala.collection.mutable.Map.empty[String, Connection]

  def init(url: String): Unit =
    val c = ConnectionManager.synchronized {
      connections.getOrElseUpdate(url, make(url))
    }
    // touch so the first real query pays no first-connection cost
    c.getMetaData.getURL

  def get(url: String): Connection = ConnectionManager.synchronized {
    connections.getOrElseUpdate(url, make(url))
  }

  private def make(url: String): Connection =
    java.sql.DriverManager.getConnection(url)
