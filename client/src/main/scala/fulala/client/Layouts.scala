// ============================================================================
// Layouts — page chrome. Faithful port of the Nuxt layouts/*:
//   admin    → origami paper shell (sidebar + auth gate)   [layouts/admin.vue]
//   default  → marketing shell (header nav + footer)
//   minimal  → bare (login, tap)
//   ordering → full-bleed guest order surface (Scan/Order/Tracker)
//   fluid    → edge-to-edge canvas/TV demo
// Main.scala maps Page → component; shell() wraps each page in its chrome.
// The admin shell owns the auth gate (resolve session → redirect to /admin/login).
// ============================================================================
package fulala.client

import com.raquo.laminar.api.L.*
import com.raquo.laminar.api.features.unitArrows
import fulala.client.state.{AuthStore, LocaleStore}
import fulala.client.components.LanguageToggle

// --- admin nav configuration (mirrors Nuxt useNavCustomization grouped IA) ----
case class NavItem(id: String, labelKey: String, page: Page, capability: String)
case class NavSection(label: String, items: List[NavItem])

object AdminNav:
  private val all: List[NavSection] = List(
    NavSection("Operations", List(
      NavItem("dashboard", "admin.nav.dashboard", Dashboard, "order:read"),
      NavItem("board", "admin.nav.board", Board, "kitchen:read"),
      NavItem("walk-in", "admin.nav.walk-in", WalkIn, "order:write"),
      NavItem("history", "admin.nav.history", History, "order:read"),
      NavItem("activity", "admin.nav.activity", Activity, "order:read"),
      NavItem("analytics", "admin.nav.analytics", Analytics, "analytics:read"),
    )),
    NavSection("Service", List(
      NavItem("reservations", "admin.nav.reservations", AdminReservations, "order:read"),
      NavItem("seating", "admin.nav.seating", Seating, "store:read"),
      NavItem("qr", "admin.nav.qr", Qr, "store:write"),
    )),
    NavSection("Menu", List(
      NavItem("menu-editor", "admin.nav.menu", MenuEditor, "menu:read"),
      NavItem("displays", "admin.nav.displays", Displays, "menu:read"),
      NavItem("visual-builder", "admin.nav.visual-builder", VisualBuilder, "menu:write"),
      NavItem("events", "admin.nav.events", Events, "menu:write"),
    )),
    NavSection("Manage", List(
      NavItem("stores", "admin.nav.stores", Stores, "store:read"),
      NavItem("procurement", "admin.nav.procurement", Procurement, "procurement:read"),
      NavItem("operations", "admin.nav.operations", Operations, "inventory:read"),
      NavItem("staff", "admin.nav.users", Settings, "staff:read"),
    )),
    NavSection("Design", List(
      NavItem("theme", "admin.nav.theme", Theme, "store:write"),
      NavItem("layout", "admin.nav.layout", Layout, "store:write"),
      NavItem("gallery", "admin.nav.gallery", AdminGallery, "menu:read"),
      NavItem("media", "admin.nav.media", Media, "menu:write"),
      NavItem("schedule", "admin.nav.schedule", Schedule, "menu:write"),
      NavItem("states", "admin.nav.states", States, "menu:write"),
      NavItem("print", "admin.nav.print", Print, "menu:read"),
      NavItem("nfc-cards", "admin.nav.nfc", NfcCards, "store:write"),
    )),
  )

  /** Sections whose items the current user can access (capability gate). */
  def visible: List[NavSection] =
    all.map(s => s.copy(items = s.items.filter(i => AuthStore.can(i.capability))))
      .filter(_.items.nonEmpty)

object Layouts:
  // --- admin shell (origami paper) ------------------------------------------
  def adminShell(content: () => HtmlElement): HtmlElement =
    // Resolve the session once on mount.
    val _ = EventStream.fromValue(()).foreach(_ => AuthStore.fetchMe())(unsafeWindowOwner)
    val collapsedVar = Var(false)

    div(
      cls := "paper-app",
      child <-- AuthStore.ready.signal.map {
        case false =>
          div(cls := "paper-auth-loading", div(cls := "spinner"))
        case true =>
          AuthStore.currentUser() match
            case None => div() // Main redirects to login
            case Some(_) =>
              div(
                cls := "paper-app-inner",
                cls.toggle("paper-app-inner--collapsed") <-- collapsedVar.signal,

                div(cls := "paper-creases",
                  div(cls := "crease crease-1"),
                  div(cls := "crease crease-2"),
                  div(cls := "crease crease-3"),
                  div(cls := "crease crease-4"),
                ),

                asideTag(cls := "paper-sidebar",
                  child.maybe <-- AuthStore.user.signal.map(_.map { u =>
                    div(cls := "paper-actor",
                      span(cls := s"paper-actor-dot paper-actor-dot--${u.role}"),
                      div(cls := "paper-actor-info",
                        span(cls := "paper-actor-name", u.name),
                        span(cls := "paper-actor-role", u.role),
                      ),
                    )
                  }),

                  div(cls := "paper-sidebar-brand",
                    img(src := "/assets/logo-round.jpg", alt := "FULALA", cls := "paper-logo",
                      width := "48", height := "48"),
                    span(cls := "paper-brand-name", "FULALA"),
                  ),

                  navTag(cls := "paper-nav",
                    children <-- AuthStore.isAuthenticated.signal.map { _ =>
                      AdminNav.visible.flatMap { sec =>
                        div(cls := "paper-nav-section",
                          span(cls := "paper-nav-section-label", sec.label),
                          sec.items.map { item =>
                            a(child.text <-- LocaleStore.t(item.labelKey, item.id),
                              href := "#",
                              cls := "paper-nav-item",
                              cls.toggle("paper-nav-active") <-- Router.pageSignal.map(_ == item.page),
                              onClick.preventDefault --> { Router.push(item.page) },
                            )
                          },
                        ) :: Nil
                      }
                    },
                  ),

                  div(cls := "paper-sidebar-footer",
                    div(cls := "paper-locale-switch",
                      List("en", "cs", "zh").map { l =>
                        button(l.toUpperCase,
                          cls := "paper-locale-btn",
                          cls.toggle("paper-locale-btn-active") <-- LocaleStore.locale.signal.map(_ == l),
                          onClick.preventDefault --> { LocaleStore.setLocale(l) },
                        )
                      },
                    ),
                    a(cls := "paper-back-link", href := "#/", "← Customer view"),
                    button(cls := "paper-logout",
                      onClick.preventDefault --> { AuthStore.logout(); Router.goToLogin() },
                      span("Sign out"),
                    ),
                  ),
                ),

                button(
                  cls := "paper-sidebar-toggle",
                  cls.toggle("paper-sidebar-toggle--collapsed") <-- collapsedVar.signal,
                  child.text <-- collapsedVar.signal.map(if _ then "»" else "«"),
                  onClick.preventDefault --> { collapsedVar.update(!_) },
                ),

                mainTag(cls := "paper-main",
                  div(cls := "paper-page",
                    div(cls := "paper-corner-fold"),
                    div(cls := "paper-content",
                      div(cls := "paper-content-scroll", content()),
                    ),
                  ),
                ),
              )
      },
    )

  // --- marketing/public shell (header nav + language) ------------------------
  def publicShell(content: () => HtmlElement): HtmlElement =
    div(
      cls := "public-shell",
      headerTag(cls := "public-nav",
        a(cls := "public-nav-home", href := "#/",
          img(src := "/assets/logo-round.jpg", alt := "FULALA", cls := "public-nav-logo"),
        ),
        navTag(cls := "public-nav-links",
          List(
            "nav.story" -> Story,
            "nav.menu" -> MenuDisplay,
            "nav.reservations" -> Reservations,
            "nav.contact" -> Contact,
          ).map { case (key, page) =>
            a(child.text <-- LocaleStore.t(key, key.stripPrefix("nav.")),
              href := "#",
              cls := "public-nav-link",
              cls.toggle("public-nav-active") <-- Router.pageSignal.map(_ == page),
              onClick.preventDefault --> { Router.push(page) },
            )
          },
        ),
        div(cls := "public-nav-lang", LanguageToggle()),
      ),
      content(),
    )

  // --- minimal (login / tap) -------------------------------------------------
  def minimalShell(content: () => HtmlElement): HtmlElement =
    div(cls := "public-shell",
      headerTag(cls := "public-nav",
        a(cls := "public-nav-home", href := "#/",
          img(src := "/assets/logo-round.jpg", alt := "FULALA", cls := "public-nav-logo"),
        ),
        div(cls := "public-nav-lang", LanguageToggle()),
      ),
      content(),
    )

  // --- full-bleed (ordering / canvas / TV / member / reserve) ----------------
  def bare(content: () => HtmlElement): HtmlElement = content()

  // Map a page to its shell.
  def shell(page: Page, content: () => HtmlElement): HtmlElement = page match
    case p if Router.isAdmin(p)            => adminShell(content)
    case Login | Tap | Account              => minimalShell(content)
    case Scan(_) | Order | Tracker(_) | TvScreen(_) | TvPreview(_) | FluidIndex |
         CanvasDemo | ReserveFlow(_) | Reserve | Member | MenuDisplay | Gallery |
         Story | Contact | Catering | Reservations | Home | NotFound => bare(content)
    case _                                  => publicShell(content)
end Layouts
