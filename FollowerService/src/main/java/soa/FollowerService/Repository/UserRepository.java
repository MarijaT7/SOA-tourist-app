package soa.FollowerService.Repository;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;
import soa.FollowerService.Model.User;

import java.util.List;

@Repository
public interface UserRepository extends Neo4jRepository<User, Long> {

    @Query("MATCH (u:User {id:$userId})-[:FOLLOWS]->(f) RETURN f")
    List<User> findFollowing(Long userId);
    @Query("MATCH (u:User {id:$userId})<-[:FOLLOWS]-(f) RETURN f")
    List<User> findFollowers(Long userId);

    @Query("""
        MATCH (u:User {id:$userId})-[:FOLLOWS]->(f)-[:FOLLOWS]->(rec)
        WHERE NOT (u)-[:FOLLOWS]->(rec) AND u <> rec
        RETURN DISTINCT rec
    """)
    List<User> recommendUsers(Long userId);
}
