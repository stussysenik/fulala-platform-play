// ============================================================================
// Fulala client — Scala.js + Laminar. Single-page app mounted on #app.
// Main owns three responsibilities:
//   1. Resolve the session once on boot (AuthStore.fetchMe).
//   2. Gate admin pages reactively — bounce to /admin/login when an unauthed
//      user lands on a staff surface; bounce /admin/login → /admin once authed.
//      (Mirrors the Nuxt admin.vue onMounted guard.)
//   3. Route every Page through its chrome (Layouts.shell) + component (Pages).
// ============================================================================
package fulala.client

import com.raquo.laminar.api.L._
import org.scalajs.dom
import fulala.client.state.AuthStore

object Main:
  def main(args: Array[String]): Unit =
    AuthStore.fetchMe()

    // Reactive auth gate: derive the *allowed* page from (page, user, ready).
    val gated: Signal[Page] =
      Signal.combine(Router.pageSignal, AuthStore.user, AuthStore.ready).map {
        case (page, user, ready) =>
          val authed = user.isDefined
          if Router.isAdmin(page) && page != Login && (!authed && ready) then Login
          else if page == Login && authed then Dashboard
          else page
      }

    // Sync the URL when the gate overrides the page. Done in a foreach (observer)
    // rather than inside the render map so we never pushState mid-derivation.
    gated.foreach { g =>
      val cur = Router.currentPageNow()
      if g != cur then Router.replace(g)
    }(unsafeWindowOwner)

    val app = div(
      child <-- gated.map { page =>
        Layouts.shell(page, () => Pages.render(page))
      },
    )

    val container = dom.document.querySelector("#app")
    render(container, app)
end Main
