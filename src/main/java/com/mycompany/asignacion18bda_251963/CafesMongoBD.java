/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.mycompany.asignacion18bda_251963;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Filters.in;
import static com.mongodb.client.model.Filters.lt;
import static com.mongodb.client.model.Filters.lte;
import static com.mongodb.client.model.Filters.or;
import static com.mongodb.client.model.Filters.regex;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.inc;
import static com.mongodb.client.model.Updates.set;
import java.util.Arrays;
import org.bson.Document;



/**
 *
 * @author Jenifer Maribel Alamea Flores
 */
public class CafesMongoBD {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("restaurantes");
        MongoCollection<Document> cafes = db.getCollection("cafes");
        
        //Insertar un documento
        Document cafe1 = new Document("name", "Café de la Plaza")
                .append("stars", 4.3)
                .append("categories", Arrays.asList("Café", "Postres", "Desayuno"));
        cafes.insertOne(cafe1);
        
        //Insertar varios
        Document cafe2 = new Document("name", "Expresso Express")
                .append("stars", 4.8)
                .append("categories", Arrays.asList("Café", "Rápido", "Takeaway"));
        
        Document cafe3 = new Document("name", "The Tea House")
                .append("stars", 3.9)
                .append("categories", Arrays.asList("Te", "Infusiones", "Postres"));
        
        Document cafe4 = new Document("name", "Morning Brew")
                .append("stars", 4.3)
                .append("categories", Arrays.asList("Café", "Desayuno", "Bakery"));
        cafes.insertMany(Arrays.asList(cafe2, cafe3, cafe4));
        

        //Consultas
        System.out.println("\n Stars >= 4.5");
        cafes.find(gte("stars", 4.5)).forEach(doc -> System.out.println(doc.toJson()));
        
        System.out.println("\n Nombre que contenga la palabra Café");
        cafes.find(regex("name", "Café")).forEach(doc -> System.out.println(doc.toJson()));
        
        System.out.println("\n Categoría Postres");
        cafes.find(in("categories", "Postres")).forEach(doc -> System.out.println(doc.toJson()));
        
        System.out.println("\n Stars entre 3 y 4.3");
        cafes.find(and(gte("name", 3), lte("stars", 4.3))).forEach(doc -> System.out.println(doc.toJson()));
        
        System.out.println("\n Nombre que empieza con T");
        cafes.find(regex("name", "^T")).forEach(doc -> System.out.println(doc.toJson()));
        
        //Updates
        
        //Modificar stars a 4.5 para Morning Brew
        cafes.updateOne(eq("name", "Morning Brew"), set("stars",4.5));
        
        //Incrementar stars +0.2 para Bakery o Desayuno
        cafes.updateMany(or(in("categories", "Bakery"), 
                in("categories", "Desayuno")), 
                inc("stars", 0.2));
        
        //Agregar phone y open a Café de la Plaza
        cafes.updateOne(eq("name", "Café de la Plaza"), 
                combine(set("phone", "555-111-2222"), 
                        set("open", true)));
        
        //Eliminar Expresso Express
        cafes.deleteOne(eq("name", "Expresso Express"));
        
        //Eliminar stars < 4
        cafes.deleteMany(lt("stars", 4));
        
        //Eliminar categorias Takeaway o Infusiones
        cafes.deleteMany(or(in("categories", "Takeaway"), 
                in("categories", "Infusiones")));
        
        mongoClient.close();
        
    }
    
}
