using BlogService.Dto;
using BlogService.Model;
using BlogService.Repositories;
using Microsoft.EntityFrameworkCore;

namespace BlogService.Services
{
    public class CommentService : CommentServiceI
    {
        private readonly CommentRepoI repoI;
        public CommentService(CommentRepoI repoI)
        {
            this.repoI = repoI;
        }
        public Comment Create(CommentDto dto, string username)
        {
            var comment = new Comment
            {
                Username = username,
                Text = dto.Text,
                BlogPostId = dto.BlogPostId,
                CreatedAt = DateTime.UtcNow
            };
            return repoI.Add(comment);
        }

        public Comment Update(int id, string newText)
        {
            var existing = repoI.GetById(id);
            if (existing == null)
            {
                return null;
            }
            existing.Text = newText;
            existing.UpdatedAt = DateTime.UtcNow;

            return repoI.Update(existing);

        }
        public List<Comment> GetByBlogPostId(int blogPostId)
        {
            return repoI.GetByBlogPostId(blogPostId);
        }

    }
}
