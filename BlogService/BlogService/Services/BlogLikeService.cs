using BlogService.Model;
using BlogService.Repositories;

namespace BlogService.Services
{
  public class BlogLikeService : BlogLikeServiceI
  {
    private readonly BlogRepositoryI repository;

    public BlogLikeService(BlogRepositoryI repo){
      repository = repo;
    }

    public bool ToggleLike(int blogID, int userID){
      BlogPost? blogPost = repository.GetBlogById(blogID);
      if(blogPost == null)
        return false;
      
      var likes = new HashSet<int>(blogPost.Likes ?? new List<int>());

      if(likes.Contains(userID))
        likes.Remove(userID);
      else
        likes.Add(userID);
      
      blogPost.Likes = likes.ToList();
      repository.Update(blogPost);
      return true;
    }

    public int GetLikeCount(int blogID){
      BlogPost? blogPost = repository.GetBlogById(blogID);
      if(blogPost == null)
        return 0;

      return blogPost.Likes?.Count ?? 0;
    }
    
  }
}
