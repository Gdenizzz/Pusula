package com.pusula.app.data
import android.content.Context
import org.json.JSONArray

fun readMapCamps(context: Context): List<Campsite> {
 val records=JSONArray(context.assets.open("selected_camps.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
 return (0 until records.length()).map { i ->
  val row=records.getJSONObject(i)
  val city=row.getString("city")
  val facilities=row.optString("facilities","Tesis olanaklarını gitmeden önce doğrula.")
  Campsite(row.getString("name"),city,"OpenStreetMap'te kayıtlı kamp alanı.",facilities,"https://www.openstreetmap.org/"+row.getString("id"),row.getString("name")+" "+city,"Doğa · Tesis","İlindeki bilgi doluluğu en yüksek kayıtlar arasından seçildi.",row.getString("id"),row.getDouble("lat"),row.getDouble("lon"))
 }
}
