async function initializeCampMap() {
try {
 const readJson=async name=>{const response=await fetch(name);if(!response.ok)throw new Error('asset');return response.json();};
 const [camps,provinces]=await Promise.all([readJson('/feed/camps.json'),readJson('turkey_provinces.geojson')]);
 const map=L.map('map',{preferCanvas:true,dragging:true,touchZoom:true,scrollWheelZoom:true,doubleClickZoom:true,zoomSnap:0.5,zoomDelta:1,minZoom:3,maxZoom:18,inertia:true,fadeAnimation:true,zoomAnimation:true,markerZoomAnimation:false}).setView([39,35],5);
 window.getCampView=()=>({lat:map.getCenter().lat,lon:map.getCenter().lng,zoom:map.getZoom()});
 window.restoreCampView=(lat,lon,zoom)=>map.setView([lat,lon],zoom,{animate:false});
 const fitCountry=()=>map.fitBounds([[35.6,25.6],[42.2,44.9]],{padding:[18,24],maxZoom:6,animate:false});
 window.resetCampView=fitCountry;fitCountry();
 const status=document.getElementById('status');
 L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:18,keepBuffer:0,updateWhenIdle:true,attribution:'© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>' }).addTo(map).on('tileerror',()=>{status.textContent='Harita zemini yüklenemedi';status.classList.add('map-warning');});
 const boundaries=L.geoJSON(provinces,{attribution:'<a href="https://www.geoboundaries.org/">geoBoundaries</a> · CC BY-SA 2.0',style:{color:'#5a796a',weight:1.25,opacity:0.75,fill:false},onEachFeature:(feature,layer)=>{const label=document.createElement('span');label.textContent=feature.properties.shapeName;layer.bindTooltip(label,{sticky:true});}}).addTo(map);
 L.control.layers(null,{'İl sınırları':boundaries},{collapsed:true}).addTo(map);
 const points=L.layerGroup().addTo(map);
 let activeCamp=null;
 map.on('popupclose',()=>{activeCamp=null;});
 map.on('click',()=>map.closePopup());
 camps.forEach(c=>{
  const marker=L.circleMarker([c.lat,c.lon],{radius:9,bubblingMouseEvents:false,color:'#165d43',weight:2,fillColor:'#28a475',fillOpacity:.85}).addTo(points);
  const box=document.createElement('div'),title=document.createElement('strong');title.textContent=c.name;box.appendChild(title);
  const info=document.createElement('p');info.textContent=c.city+(c.facilities?' · '+c.facilities:'');box.appendChild(info);
  const actions=document.createElement('div');actions.className='camp-popup-actions';
  const route=document.createElement('button');route.textContent='Yol tarifi';route.className='camp-route';route.onclick=()=>{if(window.PusulaCamp)window.PusulaCamp.directions(c.id);};actions.appendChild(route);
  const details=document.createElement('button');details.textContent='Detayları gör';details.className='camp-details';details.onclick=()=>{if(window.PusulaCamp)window.PusulaCamp.selectCamp(c.id);};actions.appendChild(details);box.appendChild(actions);
  const popup=L.popup({closeOnClick:false,maxWidth:280,offset:[0,-14],autoPanPadding:[16,16]}).setLatLng([c.lat,c.lon]).setContent(box);
  marker.bindTooltip(()=>{const preview=document.createElement('div');const name=document.createElement('strong');name.textContent=c.name;preview.appendChild(name);const city=document.createElement('div');city.textContent=c.city;preview.appendChild(city);if(c.facilities){const facilities=document.createElement('div');facilities.textContent=c.facilities;preview.appendChild(facilities);}return preview;},{direction:'top',sticky:true,opacity:1,className:'camp-preview'});
  marker.on('click',()=>{
   marker.closeTooltip();
   if(activeCamp===c.id && map.hasLayer(popup)){if(window.PusulaCamp)window.PusulaCamp.selectCamp(c.id);}
   else {map.closePopup();popup.openOn(map);activeCamp=c.id;}
  });
 });
 status.textContent=camps.length+' alan';
 window.refreshCampMap=()=>{const el=document.getElementById('map');el.style.height=Math.max(window.innerHeight,320)+'px';map.invalidateSize({animate:false});};
 window.addEventListener('resize',window.refreshCampMap);
 new ResizeObserver(()=>map.invalidateSize({animate:false})).observe(document.getElementById('map'));
 [0,250,1000].forEach(ms=>setTimeout(window.refreshCampMap,ms));
 window.__campMapReady=true;
 if(window.PusulaCamp && window.PusulaCamp.ready)window.PusulaCamp.ready(camps.length,provinces.features.length);
} catch(e) {document.getElementById('status').textContent='Harita çizimi başlatılamadı.';}
}
initializeCampMap();
