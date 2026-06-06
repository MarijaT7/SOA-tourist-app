using BlogService.Dto;
using BlogService.Model;

namespace BlogService.Services
{
    public interface CommentServiceI
    {
        Comment Create(CommentDto dto, string username);
        Comment Update(int id, string newText);
        List<Comment> GetByBlogPostId(int blogPostId);

    }
}
