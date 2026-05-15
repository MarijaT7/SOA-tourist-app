using BlogService.Model;

namespace BlogService.Repositories
{
    public interface BlogRepositoryI
    {
        List<BlogPost> GetAll();
        BlogPost Add(BlogPost blog);
        BlogPost? GetBlogById(int blogID);
        void Update(BlogPost blog);

        List<BlogPost> GetByUserId(int userId);
    }
}
