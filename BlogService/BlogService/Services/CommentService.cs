using BlogService.Dto;
using BlogService.Model;
using BlogService.Repositories;

namespace BlogService.Services
{
    public class CommentService : CommentServiceI
    {
        private readonly CommentRepoI repoI;
        public CommentService(CommentRepoI repoI)
        {
            this.repoI = repoI;
        }
        public Comment Create(CommentDto dto) {
            var comment = new Comment
            {
                Username = dto.Username,
                Text = dto.Text,
                BlogPostId = dto.BlogPostId,
                CreatedAt = DateTime.UtcNow
            };
            return repoI.Add(comment);
        }
    }
}
