using BlogService.Data;
using BlogService.Model;
using Microsoft.EntityFrameworkCore;

namespace BlogService.Repositories
{
    public class CommentRepository : CommentRepoI
    {
        private readonly BlogDbContext dbContext;
        public CommentRepository(BlogDbContext dbContext)
        {   
            this.dbContext = dbContext;
        }

        public Comment Add(Comment comment) { 
            dbContext.Comments.Add(comment);
            dbContext.SaveChanges();
            return comment;
        }

        public Comment Update(Comment comment) {
            dbContext.Comments.Update(comment);
            dbContext.SaveChanges();
            return comment;
        }
        public Comment GetById(int id) {
            return dbContext.Comments.FirstOrDefault(c => c.Id == id);
        }

        public List<Comment> GetByBlogPostId(int blogPostId)
        {
            return dbContext.Comments.Where(c => c.BlogPostId == blogPostId).ToList();
        }
    }
}
