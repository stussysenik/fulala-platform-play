// ============================================================================
// /t/:token — QR table landing. Faithful port of the Nuxt pages/t/[token].vue.
// Resolves the token to a table, binds the session, redirects to /order.
// ============================================================================
package fulala.client.pages

import com.raquo.laminar.api.L.*
import upickle.default.*
import scala.concurrent.ExecutionContext.Implicits.global
import fulala.client.state.*
import fulala.shared.ScanResult

object ScanPage:
  sealed trait State
  case object Loading extends State
  case class Invalid(code: String) extends State
  case object Valid extends State

  def apply(token: String, redirect: () => Unit): HtmlElement =
    val stateVar = Var[State](Loading)

    // Kick off the scan immediately (mirrors onMounted(resolve)).
    val _ = EventStream.fromValue(()).foreach { _ =>
      val body = write(Map("token" -> token))
      val fut = Api.post[ScanResult]("/api/qr/scan", body)
      fut.foreach { res =>
        TableSession.setSession(res.session.token, s"${res.table.label} · ${res.table.seats} seats")
        stateVar.set(Valid)
        redirect()
      }
      fut.failed.foreach { e =>
        val msg = e.getMessage.toLowerCase
        val code = if msg.contains("inactive") then "inactive" else "invalid"
        stateVar.set(Invalid(code))
      }
    }(unsafeWindowOwner)

    div(
      cls := "min-h-dvh grid place-items-center px-6",
      child.maybe <-- stateVar.signal.map {
        case Loading =>
          Some(div(
            cls := "scan-card",
            div(cls := "spinner"),
            p(cls := "scan-text", "Opening your table…"),
            p(cls := "scan-sub", ""),
          ))
        case Invalid(code) =>
          Some(div(
            cls := "scan-card",
            div(cls := "scan-icon scan-icon-bad", "✕"),
            h1(cls := "scan-title",
              if code == "inactive" then "Code has changed" else "Code not valid"),
            p(cls := "scan-hint",
              if code == "inactive"
              then "This QR code is no longer valid. Please ask staff for the current one."
              else "Please ask staff for a fresh QR code."),
          ))
        case Valid => None // redirecting
      },
    )
end ScanPage
