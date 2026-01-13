package com.yourname.mongoapp.ui;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.Arrays;

public class Analytics {

    private final MongoDatabase db;

    public Analytics(MongoDatabase db) {
        this.db = db;
    }

    // -------------------
    // COUNT DOCUMENTS
    // -------------------
    public long countDocs(String collection, Document filter) {
        MongoCollection<Document> col = db.getCollection(collection);
        return col.countDocuments(filter);
    }

    // -------------------
    // AGGREGATE ONE VALUE: SUM, AVG, MIN, MAX
    // -------------------
    public Document aggregateOne(String collection, String field, String operator, Document filter) {
        MongoCollection<Document> col = db.getCollection(collection);

        Document groupStage = new Document("$group",
                new Document("_id", null)
                        .append("value", new Document(operator, "$" + field)));

        AggregateIterable<Document> result;

        if (filter != null && !filter.isEmpty()) {
            Document matchStage = new Document("$match", filter);
            result = col.aggregate(Arrays.asList(matchStage, groupStage));
        } else {
            result = col.aggregate(Arrays.asList(groupStage));
        }

        return result.first();
    }

    // -------------------
    // GET DISTINCT FIELDS IN COLLECTION
    // -------------------
    public String[] getFields(String collection) {
        MongoCollection<Document> col = db.getCollection(collection);
        Document doc = col.find().first();
        if (doc != null) {
            return doc.keySet().toArray(new String[0]);
        }
        return new String[0];
    }
}
