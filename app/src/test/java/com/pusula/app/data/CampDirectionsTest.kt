package com.pusula.app.data
import org.junit.Assert.*
import org.junit.Test
import java.net.URI
import java.net.URLDecoder

class CampDirectionsTest {
 private fun parameters(url:String)=URI(url).rawQuery.split("&").associate { part -> val pair=part.split("=",limit=2); pair[0] to URLDecoder.decode(pair[1],"UTF-8") }
 @Test fun mapRecordUsesItsCoordinatesWithoutSendingAnOrigin() {
  val camp=Campsite("Test kamp", "Test il", "", "", "", "Test kamp", "Doğa", "").copy(latitude=40.123,longitude=32.456)
  val query=parameters(campDirectionsUrl(camp))
  assertEquals("40.123,32.456",query["destination"])
  assertEquals("1",query["api"])
  assertFalse(query.containsKey("origin"))
 }
 @Test fun nameFallbackIsEncodedAsOneDestination() {
  val camp=Campsite("Test kamp", "Test il", "", "", "", "Test kamp", "Doğa", "").copy(mapQuery="Göl kamp &origin=başka yer")
  val query=parameters(campDirectionsUrl(camp))
  assertEquals(camp.mapQuery,query["destination"])
  assertFalse(query.containsKey("origin"))
 }
 @Test fun invalidCoordinateFallsBackToThePlaceQuery() {
  val camp=Campsite("Test kamp", "Test il", "", "", "", "Test kamp", "Doğa", "").copy(latitude=100.0,longitude=32.0)
  assertEquals(camp.mapQuery,parameters(campDirectionsUrl(camp))["destination"])
 }
}
