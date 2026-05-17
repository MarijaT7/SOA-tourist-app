package soa.FollowerService.Repository;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;
import soa.FollowerService.Model.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends Neo4jRepository<User, Long> {

    @Query("MATCH (u:User {userId:$id}) RETURN u")
    Optional<User> findUserByCustomId(Long id);
    @Query("MATCH (u:User {userId:$userId})-[:FOLLOWS]->(f) RETURN f")
    List<User> findFollowing(Long userId);
    @Query("MATCH (u:User {userId:$userId})<-[:FOLLOWS]-(f) RETURN f")
    List<User> findFollowers(Long userId);
    @Query("""
        MATCH (a:User {userId: $followerId})
        MATCH (b:User {userId: $followeeId})
        MERGE (a)-[:FOLLOWS]->(b)
    """)
    void createFollowRelationship(Long followerId, Long followeeId);

    @Query("""
        MATCH (u:User {userId:$userId})-[:FOLLOWS]->(f)-[:FOLLOWS]->(rec)
        WHERE NOT (u)-[:FOLLOWS]->(rec) AND u <> rec
        RETURN DISTINCT rec.userId
    """)
    List<Long> recommendUserIds(Long userId);
}
