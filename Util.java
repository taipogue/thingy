import java.lang.Math;
import java.util.ArrayList;

enum HorizontalDatum{
    WGS84, NAD83, NAD27
}

enum VerticalDatum{
    CGVD2013, CGVD28
}



public class Util{
    public static DMS ddToDMS(double dd){
        return new DMS(
            (int) dd,
            (int) ((dd-(int)(dd))*60),
            (((dd-(int)(dd))*60) - (int)((dd-(int)(dd))*60))*60
        );
    }

    //mabe be able to be mutable in the furture
    public static UTMZone defaultUTMZone = new UTMZone(11, 'U');
    public static ThreeTMZone defaultThreeTMZone = new ThreeTMZone(117, 'W');
    public static HorizontalDatum defaultHorizontalDatum = HorizontalDatum.NAD83;
    public static VerticalDatum defaultVerticalDatum = VerticalDatum.CGVD2013;
    public static char defaultLatDirction = 'N';
    public static char defaultLonDirction = 'W';
}



/*
stores angle in degrees minutes and seconds
degrees and minutes is int, seconds is double
automatically loops around 360 (0<angle<360)
*/
class DMS{

    int d;
    int m;
    double s;

    public DMS(int d, int m, int s){
        if(m<0 || m>=60){
            throw new IllegalArgumentException(String.format("Minutes must be in the range of 0 - 59, found %d", m));
        }
        if(m<0 || m>=60){
            throw new IllegalArgumentException(String.format("Seconds must be in the range of 0 - 59, found %d", s));
        }
        this.d = d%360;
        this.m = m;
        this.s = s;
    }

    public DMS(int d, int m, double s){
        if(m<0 || m>=60){
            throw new IllegalArgumentException(String.format("Minutes must be in the range of 0 - 59, found %d", m));
        }
        if(m<0.0 || m>=60.0){
            throw new IllegalArgumentException(String.format("Seconds must be in the range of 0 - 59, found %d", s));
        }
        this.d = d%360;
        this.m = m;
        this.s = s;
    }

    

    public DMS plus(DMS toPlus){
        int tempD = this.d + toPlus.d;
        int tempM = this.m + toPlus.m;
        double tempS = this.s + toPlus.s;

        if(tempS>=60.0){
            tempS -= 60.0;
            tempM += 1;
        }
        if(tempM>=60){
            tempM -= 60;
            tempD += 1;
        }

        return new DMS(tempD, tempM, tempS);
    }

    public DMS minus(DMS toMinus){
        int tempD = this.d + toMinus.d;
        int tempM = this.m + toMinus.m;
        double tempS = this.s + toMinus.s;

        if(tempS<0){
            tempS += 60.0;
            tempM -= 1;
        }
        if(tempM<0){
            tempM += 60;
            tempD -= 1;
        }

        return new DMS(tempD, tempM, tempS);
    }

    public DMS plus(int toPlus){
        return new DMS(
            this.d += toPlus,
            this.m,
            this.s
        );
    }

    public DMS minus(int toMinus){
        return new DMS(
            this.d -= toMinus,
            this.m,
            this.s
        );
    }

    public String toString(){
        return String.format("%d°%02d'%04.1f\"", d, m, s);
    }

    public double getDD(){
        return this.d + (this.m/60.0) + (this.s/3600.0);
    }

    public double getRad(){
        return this.getDD()*(Math.PI/180);
    }

    public DMS getConjugate(){
        DMS threeSixty = new DMS(360, 0, 0);
        return threeSixty.minus(this);
    }


}//end of DMS class


//#######################################################################################################################
//#################################Coordinates and stuff#################################################################
//#######################################################################################################################

//Stroes int and char representing UTM zone
class UTMZone{
    int latZone;  // 1 - 60
    char lonZone; // C - X, excluding I and O

    public UTMZone(int latZone, char lonZone){
        this.latZone = latZone;
        this.lonZone = lonZone;
    }
    
    public String ToString(){
        return String.valueOf(latZone) + String.valueOf(lonZone);
    }
}

//same as UTM zone
class ThreeTMZone{
    int meridaian;
    char direction;

    public ThreeTMZone(int m, char d){
        meridaian = m;
        direction = d;
    }
    public String toString(){
        return String.valueOf(meridaian) + String.valueOf(direction);
    }
}

//three coordinate systems all implemeting Coor
sealed interface Coor 
    permits Latlon, UTM, ThreeTM{
    
}

final class Latlon implements Coor{
    char latDirection = Util.defaultLatDirction;
    char lonDirection = Util.defaultLonDirction;
    DMS lat;
    DMS lon;
    HorizontalDatum datum = Util.defaultHorizontalDatum;

    public Latlon(DMS lat, DMS lon){
        this.lat = lat;
        this.lon = lon;
    }

    public Latlon(DMS lat, DMS lon, HorizontalDatum datum){
        this.lat = lat;
        this.lon = lon;
        this.datum = datum;
    }
}

final class UTM implements Coor{

    UTMZone zone = Util.defaultUTMZone;
    double easting;
    double northing;
    HorizontalDatum datum = Util.defaultHorizontalDatum;

    public UTM(double easting, double northing){
        this.easting = easting;
        this.northing = northing;
    }

    public UTM(double easting, double northing, HorizontalDatum datum){
        this.easting = easting;
        this.northing = northing;
        this.datum = datum;
    }

    public UTM(double easting, double northing, UTMZone zone){
        this.easting = easting;
        this.northing = northing;

    }
}

final class ThreeTM implements Coor{

    ThreeTMZone zone = Util.defaultThreeTMZone;
    double easting;
    double northing;
    HorizontalDatum datum = Util.defaultHorizontalDatum;

    public ThreeTM(double easting, double northing){
        this.easting = easting;
        this.northing = northing;
    }

    public ThreeTM(double easting, double northing, HorizontalDatum datum){
        this.easting = easting;
        this.northing = northing;
        this.datum = datum;
    }

}
/*
class Point{

    public Point(String name, Coor coordinates, Elev elev, String desc){

    }
}
*/