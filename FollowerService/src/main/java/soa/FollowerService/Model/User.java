package soa.FollowerService.Model;

import org.springframework.data.neo4j.core.schema.*;

import java.util.ArrayList;
import java.util.List;

@Node("User")
public class User {
    @Id @GeneratedValue
    private Long id;

    @Property(name="userId")
    private Long userId;
    private String username;

    @Relationship(type="FOLLOWS", direction = Relationship.Direction.OUTGOING)
    private List<User> following= new ArrayList<>();

    public User(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<User> getFollowing() {
        return following;
    }

    public void setFollowing(List<User> following) {
        this.following = following;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
