import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.io.File;

class Location {
    int id;
    String name, type, zone, priority;
    double lat, lon;
    int waste;

    Location(int id, String name, String type, String zone,
             double lat, double lon, String priority, int waste) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.zone = zone;
        this.lat = lat;
        this.lon = lon;
        this.priority = priority;
        this.waste = waste;
    }
}

public class WasteCollectionSystem {

    // ✅ CSV LOAD
    static ArrayList<Location> loadFromCSV(String fileName) {
        ArrayList<Location> locations = new ArrayList<>();
        try {
            Scanner sc = new Scanner(new File(fileName));
            sc.nextLine();

            while (sc.hasNextLine()) {
                String[] d = sc.nextLine().split(",");

                locations.add(new Location(
                        Integer.parseInt(d[0]),
                        d[1], d[2], d[3],
                        Double.parseDouble(d[4]),
                        Double.parseDouble(d[5]),
                        d[6],
                        Integer.parseInt(d[7])
                ));
            }
            sc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return locations;
    }

    public static void main(String[] args) {

        ArrayList<Location> locations = loadFromCSV("trichy_waste_collection_dataset.csv");

        if (locations.size() == 0) {
            System.out.println("❌ CSV not loaded!");
            return;
        }

        // ✅ PRIORITY SORT
        locations.sort((a, b) -> {
            if (a.priority.equals("High") && !b.priority.equals("High")) return -1;
            if (a.priority.equals("Medium") && b.priority.equals("Low")) return -1;
            return 1;
        });

        StringBuilder markers = new StringBuilder();

        for (Location loc : locations) {

            String color = "green";
            if (loc.priority.equals("High")) color = "red";
            else if (loc.priority.equals("Medium")) color = "orange";

            markers.append(
                "var m = L.circleMarker([" + loc.lat + "," + loc.lon + "], {color:'" + color + "',radius:8})"
                + ".bindPopup('<b>" + loc.name + "</b><br>"
                + "Type:" + loc.type + "<br>"
                + "Zone:" + loc.zone + "<br>"
                + "Priority:" + loc.priority + "<br>"
                + "Waste:" + loc.waste + "kg');"
                + "m.priority='" + loc.priority + "';"
                + "m.latlng=[" + loc.lat + "," + loc.lon + "];"
                + "m.name='" + loc.name + "';"
                + "markers.push(m);\n"
            );
        }

        // ✅ HTML
        String html = "<html><head>"
                + "<link rel='stylesheet' href='https://unpkg.com/leaflet/dist/leaflet.css'/>"
                + "<style>"
                + "body{font-family:Arial;background:#f4f6f8;text-align:center;}"
                + "#map{height:500px;margin:10px;}"
                + "button{margin:5px;padding:10px 15px;border:none;border-radius:5px;cursor:pointer;}"
                + "</style>"
                + "</head><body>";

        html += "<h2>Waste Collection Optimization System</h2>";

        html += "<button onclick='filter(\"All\")'>All</button>";
        html += "<button onclick='filter(\"High\")'>High</button>";
        html += "<button onclick='filter(\"Medium\")'>Medium</button>";
        html += "<button onclick='filter(\"Low\")'>Low</button>";

        html += "<div id='map'></div>";

        html += "<p><b>Route:</b> <span id='routeText'></span></p>";
        html += "<p><b>Total Distance:</b> <span id='distanceText'></span> km</p>";

        html += "<script src='https://unpkg.com/leaflet/dist/leaflet.js'></script>";
        html += "<script>";

        html += "var map = L.map('map').setView([10.8,78.7],10);";
        html += "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map);";

        html += "var markers=[];";
        html += markers;

        html += "var routeLine;";

        // ✅ DRAW ROUTE
        html += "function drawRoute(filtered){"
              + "if(routeLine){map.removeLayer(routeLine);}"
              + "var latlngs = filtered.map(m=>m.latlng);"
              + "routeLine = L.polyline(latlngs,{color:'blue'}).addTo(map);"
              + "}";

        // ✅ UPDATE ROUTE TEXT
        html += "function updateRouteText(filtered){"
              + "var names = filtered.map(m=>m.name);"
              + "document.getElementById('routeText').innerHTML = names.join(' → ');"
              + "}";

        // ✅ HAVERSINE DISTANCE
        html += "function calculateDistance(a,b){"
              + "var R=6371;"
              + "var dLat=(b[0]-a[0])*Math.PI/180;"
              + "var dLon=(b[1]-a[1])*Math.PI/180;"
              + "var lat1=a[0]*Math.PI/180;"
              + "var lat2=b[0]*Math.PI/180;"
              + "var x=Math.sin(dLat/2)*Math.sin(dLat/2)+"
              + "Math.sin(dLon/2)*Math.sin(dLon/2)*Math.cos(lat1)*Math.cos(lat2);"
              + "var c=2*Math.atan2(Math.sqrt(x),Math.sqrt(1-x));"
              + "return R*c;"
              + "}";

        // ✅ TOTAL DISTANCE
        html += "function updateDistance(filtered){"
              + "var total=0;"
              + "for(let i=0;i<filtered.length-1;i++){"
              + "total+=calculateDistance(filtered[i].latlng,filtered[i+1].latlng);}"
              + "document.getElementById('distanceText').innerHTML=total.toFixed(2);"
              + "}";

        // ✅ FILTER
        html += "function filter(type){"
              + "markers.forEach(m=>map.removeLayer(m));"
              + "var filtered=[];"
              + "markers.forEach(m=>{"
              + "if(type=='All'||m.priority==type){m.addTo(map);filtered.push(m);}"
              + "});"
              + "drawRoute(filtered);"
              + "updateRouteText(filtered);"
              + "updateDistance(filtered);"
              + "}";

        // ✅ DEFAULT LOAD
        html += "markers.forEach(m=>m.addTo(map));";
        html += "drawRoute(markers);";
        html += "updateRouteText(markers);";
        html += "updateDistance(markers);";

        html += "</script></body></html>";

        try {
            FileWriter fw = new FileWriter("output.html");
            fw.write(html);
            fw.close();
            System.out.println("✅ FINAL OUTPUT GENERATED: output.html");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
