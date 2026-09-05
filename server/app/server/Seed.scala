// ============================================================================
// Seed — faithful port of the Nuxt server/db/seed.ts. Seeds core data
// (store, categories, 28 menu items, gallery, TV screens, floors/tables, QR
// codes, test orders & reservations) only when the DB is empty.
// ============================================================================
package fulala.server

import javax.inject.{Inject, Singleton}
import org.mindrot.jbcrypt.BCrypt

@Singleton
class Seed @Inject()(db: Db):
  def seedIfEmpty(): Unit =
    val c = db.conn
    // Guard: both categories AND dining_tables must be populated. Checking only
    // categories would silently skip any seed tables added after the first seed
    // (dining_tables, qr_codes, orders…) — leaving a partial DB behind.
    val cats = c.createStatement().executeQuery("SELECT COUNT(*) FROM categories")
    val catCount = if cats.next() then cats.getInt(1) else 0
    cats.close()
    val tbls = c.createStatement().executeQuery("SELECT COUNT(*) FROM dining_tables")
    val tblCount = if tbls.next() then tbls.getInt(1) else 0
    tbls.close()
    if catCount > 0 && tblCount > 0 then return
    seedCoreData()

  private def now(): Long = System.currentTimeMillis()

  private def hashPassword(pw: String): String = BCrypt.hashpw(pw, BCrypt.gensalt())

  private def j(v: Any): String = v match
    case null => "null"
    case None => "null"
    case s: String => s
    case other => other.toString

  private def seedCoreData(): Unit =
    val c = db.conn
    c.createStatement().execute("PRAGMA foreign_keys = OFF")
    val tables = List(
      "order_ledger", "payments", "order_lines", "orders", "sessions", "login_attempts",
      "users", "game_profiles", "menu_items", "categories", "gallery_images",
      "display_sections", "tv_screens", "qr_codes", "table_sessions", "dining_tables",
      "floor_plans", "reservations", "order_counters", "print_jobs", "ledger_head",
      "settings", "canvas_docs",
    )
    tables.foreach(t => c.createStatement().execute(s"DELETE FROM $t"))
    c.createStatement().execute("PRAGMA foreign_keys = ON")

    val n = now()
    // store
    c.createStatement().execute(
      s"INSERT INTO stores (id,name,slug,timezone,currency,isActive,createdAt,updatedAt) VALUES ('store-fulala','FULALA','fulala','Europe/Prague','CZK',1,$n,$n)")
    // users (password: fulala123 / admin123)
    val users = List(
      ("u-admin", "admin@fulala.cz", "Admin", "owner", "admin123"),
      ("u-owner", "owner@fulala.local", "Owner", "owner", "fulala123"),
      ("u-mgr", "mgr@fulala.local", "Manager", "manager", "fulala123"),
      ("u-waiter", "waiter@fulala.local", "Waiter", "waiter", "fulala123"),
      ("u-kitchen", "kitchen@fulala.local", "Kitchen", "kitchen", "fulala123"),
    )
    val uSt = c.prepareStatement("INSERT INTO users (id,email,name,passwordHash,role,isActive,createdAt,updatedAt) VALUES (?,?,?,?,?,?,?,?)")
    users.foreach { case (id, email, name, role, pw) =>
      uSt.setString(1, id); uSt.setString(2, email); uSt.setString(3, name)
      uSt.setString(4, hashPassword(pw)); uSt.setString(5, role)
      uSt.setInt(6, 1); uSt.setLong(7, n); uSt.setLong(8, n); uSt.executeUpdate()
    }

    // categories
    val cats = List(
      ("cat-steamed-dumplings", "steamed-dumplings", "STEAMED DUMPLINGS", "PARNÍ KNEDLÍČKY", "Starters / Předkrmy", 1),
      ("cat-noodle-soups", "noodle-soups", "NOODLE SOUPS", "POLÉVKY S NUDLEMI", "Mains / Hlavní jídla", 2),
      ("cat-extras", "extras", "EXTRAS", "EXTRA", null, 3),
      ("cat-drinks", "drinks", "DRINKS", "NÁPOJE", null, 4),
      ("cat-baos-buns", "baos-buns", "BAOS & BUNS", "BAO BUCHTY", null, 5),
      ("cat-rice", "rice", "RICE", "RÝŽE", null, 6),
      ("cat-wontons", "wontons", "WONTONS", "WONTONY", null, 7),
    )
    val cSt = c.prepareStatement("INSERT INTO categories (id,name,displayName,displayNameLocal,subtitle,sortOrder,isActive) VALUES (?,?,?,?,?,?,1)")
    cats.foreach { case (id, name, dn, dnl, sub, so) =>
      cSt.setString(1, id); cSt.setString(2, name); cSt.setString(3, dn)
      cSt.setString(4, dnl); if sub != null then cSt.setString(5, sub) else cSt.setNull(5, java.sql.Types.VARCHAR)
      cSt.setInt(6, so); cSt.executeUpdate()
    }

    // menu items (28, from live menu.fulala.cz)
    val IMG = Map(
      "kg225xv0rvfxrsqy67hq2h2nr588vekg" -> "/food/kg225xv0rvfxrsqy67hq2h2nr588vekg.webp",
      "kg28mw3jh58twq18r6kfn2dgk988tads" -> "/food/kg28mw3jh58twq18r6kfn2dgk988tads.webp",
      "kg2d29y0t9n3epmvh6572n4jxn88vx4z" -> "/food/kg2d29y0t9n3epmvh6572n4jxn88vx4z.webp",
      "kg2fz83g24dm7wnf9j2k6f4k4n88v54j" -> "/food/kg2fz83g24dm7wnf9j2k6f4k4n88v54j.webp",
      "kg2b475791v8xt5n07n9qw02t188j7st" -> "/food/kg2b475791v8xt5n07n9qw02t188j7st.webp",
      "kg27eabvm7vswwxm6yxrk8d0rd88jw2c" -> "/food/kg27eabvm7vswwxm6yxrk8d0rd88jw2c.webp",
      "kg26r4yy41ptmx2vs6x6c85gm589aghw" -> "/food/kg26r4yy41ptmx2vs6x6c85gm589aghw.webp",
      "kg21fbb5rczayqdx8ppwptm7m988kf6j" -> "/food/kg21fbb5rczayqdx8ppwptm7m988kf6j.webp",
      "kg20fmzsn9fhmd6a94bhz2m2bn88tpcy" -> "/food/kg20fmzsn9fhmd6a94bhz2m2bn88tpcy.webp",
      "kg2adn79299anmphffbqcjcndx88v9gv" -> "/food/kg2adn79299anmphffbqcjcndx88v9gv.webp",
      "kg252k00kxf58182kftdf2qa5d88txxh" -> "/food/kg252k00kxf58182kftdf2qa5d88txxh.webp",
      "kg27k88zjhchq3tx1f0f5p03jd89bq8q" -> "/food/kg27k88zjhchq3tx1f0f5p03jd89bq8q.webp",
      "kg231sp7ptzxvv936bxpmz42r189a6cr" -> "/food/kg231sp7ptzxvv936bxpmz42r189a6cr.webp",
      "kg2cz9049qg6d59f2p1asvhazh89baqs" -> "/food/kg2cz9049qg6d59f2p1asvhazh89baqs.webp",
      "kg293nzqq3hg9jb5235cm0n2nn89b9m6" -> "/food/kg293nzqq3hg9jb5235cm0n2nn89b9m6.webp",
      "kg239v8qfvbzrzrf7ketbwwczd89bn2a" -> "/food/kg239v8qfvbzrzrf7ketbwwczd89bn2a.webp",
      "kg2bxn1y6nydynnyenem2cbyex88j9j0" -> "/food/kg2bxn1y6nydynnyenem2cbyex88j9j0.webp",
      "kg22wzmdwshp9kaxcnye5y0qmh88kzst" -> "/food/kg22wzmdwshp9kaxcnye5y0qmh88kzst.webp",
    )
    def img(id: String): String = IMG.getOrElse(id, "")
    val items: List[(String,String,String,Int,String,Int,String,String,String,String,Int,Int,String,String,String)] = List(
      ("item-1","Shrimp Har Gow Dumplings (Steamed / Fried)","Crystal shrimp dumplings",189,"cat-steamed-dumplings",1,"🦐","Krevetové knedlíčky Har Gow 🦐 (Pářené / Smažené)","虾饺","Garnelen-Har-Gow-Dumplings (Gedämpft / Gebraten)",1,0,"6ks","[\"1a\",\"2\",\"6\",\"11\"]",img("kg225xv0rvfxrsqy67hq2h2nr588vekg")),
      ("item-2","Chinese Cabbage Pork Dumplings (steamed / fried)","Steamed pork dumplings with napa cabbage",179,"cat-steamed-dumplings",2,"🐖","Vepřové knedlíčky s čínským zelím 🐖 (Pářené / Smažené)","猪肉蒸饺","Schweinefohl-Dumplings mit Chinakohl (Gedämpft / Gebraten)",1,0,"6ks","[\"1\",\"6\"]",img("kg28mw3jh58twq18r6kfn2dgk988tads")),
      ("item-3","Beef & Onion Dumplings (Steamed / Fried)","Steamed beef dumplings with onion",209,"cat-steamed-dumplings",3,"🐂","Hovězí knedlíčky s cibulí 🐂 (Pářené / Smažené)","牛肉蒸饺","Rindfisch-Zwiebel-Dumplings (Gedämpft / Gebraten)",1,0,"6ks","[\"1\",\"6\"]",img("kg2d29y0t9n3epmvh6572n4jxn88vx4z")),
      ("item-4","Chicken Chinese Dumplings (Steamed or Fried)","Chicken dumplings with spinach, corn and cheese",199,"cat-steamed-dumplings",4,"🐔","Kuřecí knedlíčky se sýrem 🐓 (Pářené / Smažené)","鸡肉奶酪","Hähnchen-Dumplings mit Spinat, Mais und Käse (Gedämpft / Gebraten)",1,0,"6ks","[\"1\",\"3\",\"7\"]",img("kg2fz83g24dm7wnf9j2k6f4k4n88v54j")),
      ("item-5","Sweet steam bao with custard filling","Sweet steamed bun with custard filling",89,"cat-steamed-dumplings",5,"🍮","Bao se zlatým vanilkovým krémem","玉兔奶黄包","Süßes Bao mit Vanillecreme-Füllung",0,1,"3ks","[\"1\",\"3\",\"7\"]",img("kg2b475791v8xt5n07n9qw02t188j7st")),
      ("item-6","Sweet steam bao with red bean paste","Sweet peach-shaped buns with red bean paste",89,"cat-steamed-dumplings",6,"🫘","Bao se sladkou fazolovou pastou 🫘","寿桃豆沙包","Süßes Bao mit Rotbohnenpaste",0,1,"3ks","[\"1\",\"6\"]",img("kg27eabvm7vswwxm6yxrk8d0rd88jw2c")),
      ("item-7","Fresh Noodles with Braised Beef Brisket (In-soup or Tossed)","Tossed or in rich beef broth hand-pulled noodles with braised brisket",319,"cat-noodle-soups",1,"🐂","Čerstvé nudle s dušeným hovězím 🐂 (S polévkou / Smažené)","牛腩面","Frische Nudeln mit geschmortem Rinderbraten (In der Suppe / Gerührt)",1,0,null,"[\"1\",\"6\"]",img("kg26r4yy41ptmx2vs6x6c85gm589aghw")),
      ("item-8","Chongqing Wanza Noodles (In-soup / Tossed)","Fresh noodles with wanza topping",309,"cat-noodle-soups",2,"🫛","Wangza nudle 🫛 (S polévkou / Smažené)","重庆碗杂面","Chongqing-Wanza-Nudeln (In der Suppe / Gerührt)",1,0,null,"[\"1\",\"6\"]",img("kg21fbb5rczayqdx8ppwptm7m988kf6j")),
      ("item-9","Fresh Noodles with Minced Pork & Seasonal Vegetables (In-soup or Tossed)","Fresh noodles topped with minced pork and seasonal vegetables",289,"cat-noodle-soups",3,"🐖","Tradiční čínské nudle s mletým vepřovým a zeleninkou 🐖 (S polévkou / Smažené)","猪肉面","Frische Nudeln mit Schweinehack und Gemüse (In der Suppe / Gerührt)",1,0,null,"[\"1\",\"6\"]",img("kg20fmzsn9fhmd6a94bhz2m2bn88tpcy")),
      ("item-10","Fresh Noodles with Eggplant (In-soup or Tossed)","Fresh noodles with braised eggplant, vegetarian",269,"cat-noodle-soups",4,"🍆","Lilkové nudle (S polévkou / Smažené ) 🍆","茄子素面","Frische Nudeln mit Auberginen (In der Suppe / Gerührt), vegetarisch",1,0,null,"[\"1\",\"6\"]",img("kg2adn79299anmphffbqcjcndx88v9gv")),
      ("item-11","Diced Chicken with Red & Green Peppers Noodles (In-soup or Tossed)","Fresh noodles with diced chicken, red and green peppers",279,"cat-noodle-soups",5,"🐔","Kuřecí nudle s červenou a zelenou paprikou 🐓 (S polévkou / Smažené)","青红椒炒鸡丁","Frische Nudeln mit Hähnchenwürfeln und Paprika (In der Suppe / Gerührt)",1,0,null,"[\"1\",\"6\"]",img("kg252k00kxf58182kftdf2qa5d88txxh")),
      ("item-12","Rice Noodles with Minced Pork (In-soup or Tossed)","Thick rice noodles with minced pork, gluten-free",289,"cat-noodle-soups",6,"🐖","Rýžové nudle s mletým vepřovým 🐖 (S polévkou / Smažené)","猪肉米线","Reisnudeln mit Schweinehack (In der Suppe / Gerührt), glutenfrei",1,1,null,"[\"6\"]","/food/0659_MQ.webp"),
      ("item-13","Fresh noodles with fried tofu puffs","Fresh noodles with fried tofu puffs, mushrooms",259,"cat-noodle-soups",7,"🍄","Čerstvé nudle smažené tofu pufy houby","豆腐素面","Frische Nudeln mit frittiertofu und Pilzen",0,0,null,null,"/food/0704_MQ.webp"),
      ("item-14","Boiled Egg","Add-on boiled egg",39,"cat-extras",1,"🥚","+ Vařené vejce","","+ Gekochtes Ei",0,0,null,null,null),
      ("item-15","Over-Easy Egg","Add-on over-easy egg",29,"cat-extras",2,"🍳","+ Na měkko","","+ Spiegelei",0,0,null,null,null),
      ("item-16","Extra Noodles","Extra portion of noodles",49,"cat-extras",3,"🍜","+ Nudle","","+ Extra Nudeln",0,0,null,null,null),
      ("item-17","Chicken","Extra chicken topping",79,"cat-extras",4,"🐔","+ Kuřecí","","+ Hähnchen",0,0,null,null,null),
      ("item-18","Pork","Extra pork topping",69,"cat-extras",5,"🐖","+ Vepřové","","+ Schweinefleisch",0,0,null,null,null),
      ("item-19","Beef","Extra beef topping",99,"cat-extras",6,"🐂","+ Hovězí","","+ Rindfleisch",0,0,null,null,null),
      ("item-20","Herbal Tea","Wang Herbal Tea",85,"cat-drinks",1,"🍵","Herbal Tea","王老吉","Kräutertee",1,0,null,null,img("kg27k88zjhchq3tx1f0f5p03jd89bq8q")),
      ("item-21","Soft Drink","Coca Cola or Coca Cola Zero",69,"cat-drinks",2,"🥤","Coca Cola/Zero","","Softdrink",1,0,null,null,img("kg231sp7ptzxvv936bxpmz42r189a6cr")),
      ("item-22","House-crafted cocktails","House-made lemonades",89,"cat-drinks",3,"🍋","Domácí limonády","","Hausgemachte Limonaden",1,0,null,null,img("kg2cz9049qg6d59f2p1asvhazh89baqs")),
      ("item-23","Beer","Tsingtao beer",79,"cat-drinks",4,"🍺","Tsingtao","青岛啤酒","Tsingtao Bier",1,0,null,null,img("kg293nzqq3hg9jb5235cm0n2nn89b9m6")),
      ("item-24","Coffee","Fresh coffee",65,"cat-drinks",5,"☕","Káva","","Kaffee",0,0,null,null,img("kg239v8qfvbzrzrf7ketbwwczd89bn2a")),
      ("item-25","Golden Milk","Sweet bao with milk and eggs",89,"cat-baos-buns",1,"🥛","Golden Milk","","Golden Milk",1,0,"3ks",null,img("kg2bxn1y6nydynnyenem2cbyex88j9j0")),
      ("item-26","Red Bean","Sweet bao with red bean",89,"cat-baos-buns",2,"🫘","Red Bean","","Rotbohnen-Bao",0,0,"3ks",null,"/food/0795_MQ.webp"),
      ("item-27","Taiwanese Rice","Beef and onions rice bowl",269,"cat-rice",1,"🍚","Taiwanese Rice","","Taiwanesisches Reisgericht",1,0,"1x bowl",null,null),
      ("item-28","Cantonese Wontons","Meat wontons",89,"cat-wontons",1,"🥟","Cantonese Wontons","","Kantonesische Wontons",1,0,"3ks",null,img("kg22wzmdwshp9kaxcnye5y0qmh88kzst")),
    )
    val iSt = c.prepareStatement(
      """INSERT INTO menu_items (id,name,description,price,categoryId,isAvailable,sortOrder,signatureEmoji,nameLocal,nameChinese,nameGerman,isFeatured,isGlutenFree,quantity,allergens,imageUrl,createdAt,updatedAt)
         VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)""")
    items.foreach { case (id,name,desc,price,cat,so,emoji,local,cn,de,feat,gf,qty,alg,im) =>
      iSt.setString(1,id); iSt.setString(2,name); iSt.setString(3,desc); iSt.setInt(4,price)
      iSt.setString(5,cat); iSt.setInt(6,1); iSt.setInt(7,so); iSt.setString(8,emoji)
      iSt.setString(9,local); iSt.setString(10,cn); iSt.setString(11,de)
      iSt.setInt(12,feat); iSt.setInt(13,gf)
      if qty != null then iSt.setString(14,qty) else iSt.setNull(14,java.sql.Types.VARCHAR)
      if alg != null then iSt.setString(15,alg) else iSt.setNull(15,java.sql.Types.VARCHAR)
      if im != null then iSt.setString(16,im) else iSt.setNull(16,java.sql.Types.VARCHAR)
      iSt.setLong(17,n); iSt.setLong(18,n); iSt.executeUpdate()
    }

    // floors + tables + QR codes
    val floors: List[(String,String,String,Int)] = List(("floor-main","Main Hall","1",1),("floor-patio","Patio","1",2))
    val fSt = c.prepareStatement("INSERT INTO floor_plans (id,name,level,sortOrder,isActive,createdAt) VALUES (?,?,?,?,1,?)")
    floors.foreach { case (id,name,lvl,so) => fSt.setString(1,id); fSt.setString(2,name); fSt.setString(3,lvl); fSt.setInt(4,so); fSt.setLong(5,n); fSt.executeUpdate() }
    val diningTables: List[(String,String,String,Int,Int,Int,Int)] = List(("table-1","floor-main","1",2,1,1,1),("table-2","floor-main","2",4,2,2,1),("table-3","floor-main","3",4,3,3,1),("table-4","floor-patio","P1",6,4,1,2))
    val tSt = c.prepareStatement("INSERT INTO dining_tables (id,floorId,label,seats,status,posX,posY,sortOrder,isActive,createdAt) VALUES (?,?,?,?,'free',?,?,?,1,?)")
    diningTables.foreach { case (id,fid,label,seats,so,px,py) => tSt.setString(1,id); tSt.setString(2,fid); tSt.setString(3,label); tSt.setInt(4,seats); tSt.setDouble(5,px.toDouble); tSt.setDouble(6,py.toDouble); tSt.setInt(7,so); tSt.setLong(8,n); tSt.executeUpdate() }

    // QR codes — real tokens so /t/<token> resolves on any device
    val qrSt = c.prepareStatement("INSERT INTO qr_codes (id,tableId,token,url,isActive,createdAt) VALUES (?,?,?,?,1,?)")
    diningTables.foreach { case (tid,_,_,seats,_,_,_) =>
      val token = java.util.UUID.randomUUID().toString.replace("-","").take(24)
      val tidStr = tid.toString
      val url = s"/t/$token?t=${java.net.URLEncoder.encode(tidStr,"UTF-8")}&s=$seats"
      qrSt.setString(1,s"qr-$tidStr"); qrSt.setString(2,tidStr); qrSt.setString(3,token); qrSt.setString(4,url); qrSt.setLong(5,n); qrSt.executeUpdate()
    }

    // TV screens
    val tv = List(
      ("tv-info","Welcome · FULALA","Info board · always on",null,"evergreen"),
      ("tv-dumplings","Steamed Dumplings","Předkrmy · Starters","steamed-dumplings","evergreen"),
      ("tv-noodles","Noodle Soups","Polévky s nudlemi","noodle-soups","evergreen"),
      ("tv-drinks","Drinks","Nápoje","drinks","evergreen"),
      ("tv-baos","Baos & Extras","Bao & přílohy","baos-buns","evergreen"),
      ("tv-valentines","Valentine's Special","Den sv. Valentýna","steamed-dumplings","valentines"),
    )
    val tvSt = c.prepareStatement("INSERT INTO tv_screens (slug,title,subtitle,defaultCategory,isTvScreen,archived,season,createdAt) VALUES (?,?,?,?,1,0,?,?)")
    tv.foreach { case (slug,title,sub,cat,season) => tvSt.setString(1,slug); tvSt.setString(2,title); tvSt.setString(3,sub); if cat != null then tvSt.setString(4,cat) else tvSt.setNull(4,java.sql.Types.VARCHAR); tvSt.setString(5,season); tvSt.setLong(6,n); tvSt.executeUpdate() }

    // gallery
    val gal = List(
      ("g-1","Shrimp Har Gow","food",IMG("kg225xv0rvfxrsqy67hq2h2nr588vekg")),("g-2","Pork & Cabbage Dumplings","food",IMG("kg28mw3jh58twq18r6kfn2dgk988tads")),
      ("g-3","Beef & Onion Dumplings","food",IMG("kg2d29y0t9n3epmvh6572n4jxn88vx4z")),("g-4","Chicken Dumplings","food",IMG("kg2fz83g24dm7wnf9j2k6f4k4n88v54j")),
      ("g-5","Beef Brisket Noodles","food",IMG("kg26r4yy41ptmx2vs6x6c85gm589aghw")),("g-6","Wangza Noodles","food",IMG("kg21fbb5rczayqdx8ppwptm7m988kf6j")),
      ("g-7","Minced Pork Noodles","food",IMG("kg20fmzsn9fhmd6a94bhz2m2bn88tpcy")),("g-8","Chicken Pepper Noodles","food",IMG("kg252k00kxf58182kftdf2qa5d88txxh")),
      ("g-9","Eggplant Noodles","food",IMG("kg2adn79299anmphffbqcjcndx88v9gv")),("g-10","Herbal Tea","drinks",IMG("kg27k88zjhchq3tx1f0f5p03jd89bq8q")),
      ("g-11","House Lemonade","drinks",IMG("kg2cz9049qg6d59f2p1asvhazh89baqs")),("g-12","Coffee","drinks",IMG("kg239v8qfvbzrzrf7ketbwwczd89bn2a")),
      ("g-13","Tsingtao Beer","drinks",IMG("kg293nzqq3hg9jb5235cm0n2nn89b9m6")),("g-14","Sweet Bao Custard","food",IMG("kg2b475791v8xt5n07n9qw02t188j7st")),
      ("g-15","Cantonese Wontons","food",IMG("kg22wzmdwshp9kaxcnye5y0qmh88kzst")),("g-16","Golden Milk Bao","food",IMG("kg2bxn1y6nydynnyenem2cbyex88j9j0")),
    )
    val gSt = c.prepareStatement("INSERT INTO gallery_images (id,title,category,url,sortOrder,createdAt) VALUES (?,?,?,?,?,?)")
    gal.zipWithIndex.foreach { case ((id,title,cat,url),idx) => gSt.setString(1,id); gSt.setString(2,title); gSt.setString(3,cat); gSt.setString(4,url); gSt.setInt(5,idx+1); gSt.setLong(6,n); gSt.executeUpdate() }

    // test orders (linked to real QR tokens)
    val tokenRows = c.createStatement().executeQuery("SELECT tableId, token FROM qr_codes WHERE isActive = 1")
    val tokensByTable = scala.collection.mutable.Map[String,String]()
    while tokenRows.next() do tokensByTable(tokenRows.getString("tableId")) = tokenRows.getString("token")
    tokenRows.close()
    def tok(tid: String): String = tokensByTable.getOrElse(tid, "")
    val testOrders = List(
      ("ord-1","dine_in","eat_in","confirmed","table-1","Tereza N.",List(("l-1a","item-1","Shrimp Har Gow Dumplings",189,2),("l-1b","item-22","House-crafted cocktails",89,1)),"Allergy: shellfish"),
      ("ord-2","dine_in","eat_in","preparing","table-2","Max M.",List(("l-2a","item-7","Fresh Noodles with Braised Beef Brisket",319,1),("l-2b","item-3","Beef & Onion Dumplings",209,1)),null),
      ("ord-3","dine_in","eat_in","ready","table-3","Anna K.",List(("l-3a","item-9","Fresh Noodles with Minced Pork",289,2)),null),
      ("ord-4","preorder","takeaway","pending",null,"Petr S.",List(("l-4a","item-4","Chicken Chinese Dumplings",199,1),("l-4b","item-24","Coffee",65,2)),"Pickup at 12:30"),
      ("ord-5","dine_in","eat_in","served","table-4","Klára V.",List(("l-5a","item-11","Diced Chicken with Red & Green Peppers Noodles",279,1),("l-5b","item-20","Herbal Tea",85,1)),null),
    )
    val oSt = c.prepareStatement("INSERT INTO orders (id,orderType,fulfilment,status,channel,tableToken,dayKey,dailyNumber,customerName,subtotal,tax,total,note,createdBy,createdAt,dueAt) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")
    val lSt = c.prepareStatement("INSERT INTO order_lines (id,orderId,menuItemId,name,unitPrice,quantity,options,note,sortOrder) VALUES (?,?,?,?,?,?,'[]',null,?)")
    testOrders.zipWithIndex.foreach { case ((id,ot,ful,st,tid,cust,lines,note),idx) =>
      val sub = lines.map(l => l._4 * l._5).sum
      val tax = (sub * 0.15).round.toInt
      val total = sub + tax
      val created = n - (idx * 600000)
      val dayKey = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(created))
      oSt.setString(1,id); oSt.setString(2,ot); oSt.setString(3,ful); oSt.setString(4,st); oSt.setString(5,"main")
      if tid != null then oSt.setString(6,tok(tid)) else oSt.setNull(6,java.sql.Types.VARCHAR)
      oSt.setString(7,dayKey); oSt.setInt(8,idx+1); oSt.setString(9,cust)
      oSt.setInt(10,sub); oSt.setInt(11,tax); oSt.setInt(12,total)
      if note != null then oSt.setString(13,note) else oSt.setNull(13,java.sql.Types.VARCHAR)
      oSt.setString(14,"waiter"); oSt.setLong(15,created); oSt.setLong(16,created+1800000); oSt.executeUpdate()
      lines.zipWithIndex.foreach { case ((lid,mid,name,price,qty),li) =>
        lSt.setString(1,lid); lSt.setString(2,id); lSt.setString(3,mid); lSt.setString(4,name); lSt.setInt(5,price); lSt.setInt(6,qty); lSt.setInt(7,li); lSt.executeUpdate()
      }
    }

    // test reservations
    val today = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date())
    val tomorrow = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(n+86400000))
    val res = List(
      ("res-1","Familie Müller","+420 777 111 222","mueller@example.de",4,today,"12:00","confirmed","table-2"),
      ("res-2","Tereza Nováková","+420 777 333 444","tereza@cz.eu",2,today,"13:00","pending",null),
      ("res-3","John Smith","+420 777 555 666","john@uk.co",6,tomorrow,"19:00","confirmed","table-4"),
    )
    val rSt = c.prepareStatement("INSERT INTO reservations (id,reservationType,guestName,phone,email,partySize,date,timeSlot,status,tableId,createdAt,updatedAt) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)")
    res.foreach { case (id,guest,phone,email,size,date,slot,st,tid) =>
      rSt.setString(1,id); rSt.setString(2,"table"); rSt.setString(3,guest); rSt.setString(4,phone); rSt.setString(5,email)
      rSt.setInt(6,size); rSt.setString(7,date); rSt.setString(8,slot); rSt.setString(9,st)
      if tid != null then rSt.setString(10,tid) else rSt.setNull(10,java.sql.Types.VARCHAR)
      rSt.setLong(11,n); rSt.setLong(12,n); rSt.executeUpdate()
    }

    println(s"[seed] seeded store, ${users.size} users, ${cats.size} categories, ${items.size} menu items, ${gal.size} gallery images, ${tv.size} TV screens, ${tables.size} tables, ${tables.size} QR codes, ${testOrders.size} orders, ${res.size} reservations")
  end seedCoreData
