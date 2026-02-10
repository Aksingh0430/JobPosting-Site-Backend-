package com.ak.JobList.repository;

import com.ak.JobList.model.Post;
import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SearchRepositoryImp implements SearchRepository {

    @Autowired
    private MongoClient mongoClient;

    @Override
    public List<Post> findByText(String text) {

        List<Post> posts = new ArrayList<>();

        MongoDatabase database = mongoClient.getDatabase("simons");
        MongoCollection<Document> collection = database.getCollection("JobPost");

        AggregateIterable<Document> result = collection.aggregate(
                Arrays.asList(
                        new Document("$search",
                                new Document("text",
                                        new Document("query", text)
                                                .append("path",
                                                        Arrays.asList("profile", "techs", "desc")
                                                )
                                )
                        ),
                        new Document("$sort",
                                new Document("exp", 1)
                        ),
                        new Document("$limit", 5)
                )
        );

        result.forEach(doc -> posts.add(convertDocumentToPost(doc)));

        return posts;
    }

    private Post convertDocumentToPost(Document doc) {

        Post post = new Post();

        post.setId(doc.get("_id").toString());
        post.setProfile(doc.getString("profile"));
        post.setDesc(doc.getString("desc"));
        post.setExp(doc.getInteger("exp"));

        List<String> techList = (List<String>) doc.get("techs");
        if (techList != null) {
            post.setTechs(techList.toArray(new String[0]));
        }

        return post;
    }
}
