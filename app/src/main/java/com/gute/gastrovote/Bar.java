package com.gute.gastrovote;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.HashMap;

@Entity(tableName = "bar")
public class Bar implements Serializable {
    @PrimaryKey
    private int id;
    private String barName;
    private String tapaName;
    private String tapaDesc;
    private double precio;
    private boolean done, fav;
    private float rating;
    private String review = "";
    private String telf;
    private Uri web;
    private Uri geo;




    //Constructors int id,
    public Bar (int id, String barName, String tapa, double precio){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.tapaDesc = "";
        this.precio = precio;
        this.done = false;
        this.fav = false;
        this.rating = 0.0f;
    }
    public Bar (int id, String barName, String tapa, double precio, float rating){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.tapaDesc = "";
        this.precio = precio;
        this.done = false;
        this.fav = false;
        this.rating = rating;
    }
    public Bar (int id, String barName, String tapa, double precio, boolean fav, float rating){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.tapaDesc = "";
        this.precio = precio;
        this.done = false;
        this.fav = fav;
        this.rating = rating;
    }
    public Bar (int id, String barName, String tapa, String desc, double precio){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.precio = precio;
        this.tapaDesc = desc;
        this.done = false;
        this.fav = false;
        this.rating = 0.0f;
    }
    public Bar (int id, String barName, String tapa, String desc, double precio, float rating){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.precio = precio;
        this.tapaDesc = desc;
        this.done = false;
        this.fav = false;
        this.rating = rating;
    }
    public Bar (int id, String barName, String tapa, String desc, double precio, boolean fav, float rating){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.tapaDesc = desc;
        this.precio = precio;
        this.done = false;
        this.fav = fav;
        this.rating = rating;
    }
    public Bar (int id, String barName, String tapa, String desc, double precio, boolean done, boolean fav, float rating, String telf, Uri web, Uri geo){
        this.id = id;
        this.barName = barName;
        this.tapaName = tapa;
        this.tapaDesc = desc;
        this.precio = precio;
        this.done = done;
        this.fav = fav;
        this.rating = rating;
        this.telf = telf;
        this.web = web;
        this.geo = geo;
    }

    // Getters y setters

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getBarName() {
        return barName;
    }
    public void setBarName(String barName) {
        this.barName = barName;
    }
    public String getTapaName() {
        return tapaName;
    }
    public void setTapaName(String tapaName) {
        this.tapaName = tapaName;
    }
    public String getTapaDesc() {
        return tapaDesc;
    }
    public void setTapaDesc(String tapaDesc) {
        this.tapaDesc = tapaDesc;
    }
    public double getPrecio() {
        return precio;
    }
    public void setPrecio(double precio) {
        this.precio = precio;
    }
    public boolean isDone() {
        return done;
    }
    public void setDone(boolean done) {
        this.done = done;
    }
    public boolean isFav() {
        return fav;
    }
    public void setFav(boolean fav) {
        this.fav = fav;
    }
    public float getRating() {
        return rating;
    }
    public void setRating(float rating) {
        this.rating = rating;
    }
    public String getReview() {
        return review;
    }
    public void setReview(String review) {
        this.review = review;
    }
    public String getTelf() {
        return telf;
    }
    public Uri getTelfUri(){
        String[] digits = this.telf.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String digit : digits) {
            sb.append(digit);
        }
        return Uri.parse("tel:" + sb);
    }
    public void setTelf(String telf) {
        this.telf = telf;
    }
    public Uri getWeb() {
        return web;
    }
    public void setWeb(Uri web) {
        this.web = web;
    }
    public Uri getGeo() {
        return geo;
    }
    public void setGeo(Uri geo) {
        this.geo = geo;
    }


    /**
     * Generates a default bar list with 8 bars
     * @return bars the default bars hashmap
     */
    @NonNull
    public static HashMap<Integer, Bar> getDefaultBars(){
        HashMap<Integer, Bar> bars = new HashMap<>();
        bars.put(1, new Bar(1,"Bar Paco", "Tortilla de patatas", "Un clásico de la cocina española", 3.25, true, 5f));
        bars.put(2, new Bar(2,"Bar Stop", "Pulpo", "Una única rodaja de pulpo", 4.50, 2.5f));
        bars.put(3, new Bar(3,"3 Espadas", "Calamares a la romana", "Calamares con un rebozado crujiente", 6.40, 4f));
        bars.put(4, new Bar(4,"Bar Cobatillas", "Rollito de salmón", "Rollitos de salmón con queso fresco y aguacate", 4.50, 4.5f));
        bars.put(5, new Bar(5,"Bar El Guapo", "Croquetas de jamón", "croquetas rellenas de tacos de jamón serrano", 2.80, true, 3.5f));
        bars.put(6, new Bar(6,"Rosarito", "Alcachofas con jamón", "inaudito", 6.00, 3f));
        bars.put(7, new Bar(7,"Bar Santomera", "Jamón serrano y parmesano", "tacos o cortes de jamón con queso parmesano rallado", 8.15));
        bars.put(8, new Bar(8,"Bar Alquerías", "Almejas a la plancha", "Una esquisitez digna de las playas", 9.50, 4.5f));
        return bars;
    }
}
