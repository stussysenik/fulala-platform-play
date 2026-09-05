// ============================================================================
// UUID v4 generator that is safe for Scala.js. java.util.UUID pulls in
// java.security.SecureRandom which has no JS implementation, so we roll a
// tiny v4 off Math.random() — unique enough for client-side cart line ids.
// ============================================================================
package fulala.client.util

import scala.util.Random

object UUID:
  def randomUUID(): String =
    val r = Random
    val sb = new StringBuilder(36)
    var i = 0
    while i < 36 do
      i match
        case 8 | 13 | 18 | 23 => sb += '-'
        case 14                => sb += '4'            // version 4
        case 19                => sb += "89ab"((r.nextInt(4))) // variant
        case _                 => sb += "0123456789abcdef"((r.nextInt(16)))
      i += 1
    sb.toString
end UUID
