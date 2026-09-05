// ============================================================================
// Typed fetch wrapper — thin layer over dom.fetch + uPickle. Every call mirrors
// a Nuxt `$fetch(...)` in the source pages, so the request shape stays 1:1.
// ============================================================================
package fulala.client.state

import org.scalajs.dom
import upickle.default.*
import scala.concurrent.{Future, Promise}
import scala.concurrent.ExecutionContext.Implicits.global
import scala.util.Try
import scala.scalajs.js

object Api:
  /** GET a JSON endpoint and decode it. */
  def get[T: Reader](path: String): Future[T] =
    fetchRaw(path).flatMap(res =>
      if res.ok then res.text().toFuture.map(s => read[T](s))
      else Future.failed(new Exception(s"${res.status} ${res.statusText}"))
    )

  /** POST a JSON body, decode the JSON response. */
  def post[T: Reader](path: String, body: String): Future[T] =
    fetchRaw(path, method = "POST", headers = Map("Content-Type" -> "application/json"), body = Some(body))
      .flatMap(res =>
        if res.ok then res.text().toFuture.map(s => read[T](s))
        else res.text().toFuture.map(t => throw new Exception(s"${res.status}: $t"))
      )

  /** PATCH a JSON body, decode the JSON response. */
  def patch[T: Reader](path: String, body: String): Future[T] =
    fetchRaw(path, method = "PATCH", headers = Map("Content-Type" -> "application/json"), body = Some(body))
      .flatMap(res =>
        if res.ok then res.text().toFuture.map(s => read[T](s))
        else res.text().toFuture.map(t => throw new Exception(s"${res.status}: $t"))
      )

  private def fetchRaw(path: String, method: String = "GET",
    headers: Map[String, String] = Map.empty, body: Option[String] = None): Future[dom.Response] =
    val headersJs = js.Dynamic.literal()
    headers.foreach { case (k, v) => headersJs.updateDynamic(k)(v) }
    val opts = js.Dynamic.literal(
      method = method,
      headers = headersJs,
      body = body.orNull,
      credentials = "same-origin", // send/receive the session cookie (fulala_session)
    ).asInstanceOf[dom.RequestInit]
    dom.fetch(path, opts).toFuture
end Api
