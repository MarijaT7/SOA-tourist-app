using BlogService.Model;

namespace BlogService.Repositories
{
    public interface CommentRepoI
    {
        Comment Add(Comment comment);
    }
}
