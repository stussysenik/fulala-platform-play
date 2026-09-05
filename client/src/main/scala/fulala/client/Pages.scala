// ============================================================================
// Pages — the page registry. Every Page variant maps to its component here.
// Built pages (the ordering flow) are wired to their real components; pages
// not yet ported render a faithful stub that names the surface, so the whole
// app routes and the shell chrome can be exercised end-to-end from Phase 0.
// Stub entries are replaced page-by-page in Phases 1–6 (grep "STUB" to find).
// ============================================================================
package fulala.client

import com.raquo.laminar.api.L.*
import fulala.client.state.LocaleStore
import fulala.client.pages.{ScanPage, OrderPage, TrackerPage, HomePage, StoryPage,
  ContactPage, CateringPage, GalleryPage, MenuDisplayPage, TvScreenPage}

object Pages:
  /** Render a page. Admin pages that require auth are gated in Main. */
  def render(page: Page): HtmlElement = page match
    // --- ordering flow (built) ---
    case Scan(token)            => ScanPage(token, () => Router.replace(Order))
    case Order                  => OrderPage(id => Router.goToTracker(id))
    case Tracker(id)            => TrackerPage(id, () => Router.goToOrder())
    case Home                   => HomePage()

    // --- marketing & content (Phase 1) ---
    case FluidIndex             => HomePage()       // fluid-index reuses the home poster composition
    case Story                  => StoryPage()
    case Contact                => ContactPage()
    case Catering               => CateringPage()
    case Gallery                => GalleryPage()
    case MenuDisplay            => MenuDisplayPage()
    case TvScreen(slug)         => TvScreenPage(slug)
    case TvPreview(slug)        => TvScreenPage(slug) // preview shares the upright signage render

    // --- public (stubbed until later phases) ---
    case p if isPublic(p)       => stub(p)

    // --- admin (stubbed until Phases 4–6) ---
    case p if Router.isAdmin(p) => stub(p)

    case NotFound               => stub(NotFound)
    case _                      => stub(NotFound)

  private def isPublic(p: Page): Boolean = p match
    case Reservations | Reserve | ReserveFlow(_) | Member | Account | Tap | CanvasDemo => true
    case _ => false

  // Faithful stub: shows the surface name + a "coming soon" marker so the route
  // resolves and the chrome renders. Replaced by real components per phase.
  private def stub(page: Page): HtmlElement =
    div(cls := "stub-page",
      div(cls := "stub-card",
        img(src := "/assets/logo-round.jpg", alt := "FULALA", cls := "stub-logo",
          width := "64", height := "64"),
        h1(cls := "stub-title", "FULALA"),
        p(cls := "stub-name", page.toString),
        p(cls := "stub-note muted", "Coming soon"),
        a(cls := "stub-back", href := "#/", "← Back home"),
      ),
    )
end Pages
