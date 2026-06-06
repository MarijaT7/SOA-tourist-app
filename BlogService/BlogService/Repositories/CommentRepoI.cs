using BlogService.Model;

namespace BlogService.Repositories
{
    public interface CommentRepoI
    {
        Comment Add(Comment comment);
        Comment Update(Comment comment);
        Comment GetById(int id);

        List<Comment> GetByBlogPostId(int blogPostId);
    }
}
