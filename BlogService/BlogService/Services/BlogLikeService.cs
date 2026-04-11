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

      if(blogPost.Likes.Contains(userID))
        blogPost.Likes.Remove(userID);
      else
        blogPost.Likes.Add(userID);

      return true;
    }

    public int GetLikeCount(int blogID){
      BlogPost? blogPost = repository.GetBlogById(blogID);
      if(blogPost == null)
        return 0;

      return blogPost.Likes.Count;
    }
    
  }
}
