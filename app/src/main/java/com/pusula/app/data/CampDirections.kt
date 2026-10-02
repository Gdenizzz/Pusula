package com.pusula.app.data
import java.net.URLEncoder

fun campDirectionsUrl(camp: Campsite): String {
 val lat=camp.latitude; val lon=camp.longitude
 val destination=if(lat!=null && lon!=null && lat in -90.0..90.0 && lon in -180.0..180.0) "$lat,$lon" else camp.mapQuery
 return "https://www.google.com/maps/dir/?api=1&destination="+URLEncoder.encode(destination,"UTF-8")
}
