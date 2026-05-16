using BlogService.Dto;
using BlogService.Model;

namespace BlogService.Services
{
    public interface BlogPostServiceI
    {
        List<BlogPost> GetAll();
        BlogPost Create(BlogPostDto dto, int userId);
        List<BlogPost> GetPostsByUser(int userId);
    }
}
