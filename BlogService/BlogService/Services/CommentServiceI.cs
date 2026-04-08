using BlogService.Dto;
using BlogService.Model;

namespace BlogService.Services
{
    public interface CommentServiceI
    {
        Comment Create(CommentDto dto);
    }
}
