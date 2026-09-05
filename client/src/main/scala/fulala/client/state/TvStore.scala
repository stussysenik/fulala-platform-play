// ============================================================================
// TV store — screen metadata + resolved sections for the signage render.
// Faithful port of the Nuxt pages/[slug].vue data layer. Single fetch (the
// Nuxt version polls every 5s; the Scala port renders the current snapshot —
// the TV surface is a full-screen signage panel refreshed on load).
// ============================================================================
package fulala.client.state

import com.raquo.laminar.api.L.*
import upickle.default.*
import scala.concurrent.ExecutionContext.Implicits.global
import fulala.shared.MenuItem

case class TvScreenView(title: String, subtitle: Option[String]) derives ReadWriter

case class TvSection(
  id: String,
  config: Map[String, String],
  items: List[MenuItem],
) derives ReadWriter

case class TvData(
  screen: TvScreenView,
  sections: List[TvSection],
  liveDoc: Option[String],
  displayActive: Boolean,
) derives ReadWriter

object TvStore:
  private val dataVar = Var[Option[TvData]](None)
  val data: Signal[Option[TvData]] = dataVar.signal

  def load(slug: String): Unit =
    dataVar.set(None)
    Api.get[TvData](s"/api/tv/$slug").foreach { d => dataVar.set(Some(d)) }
