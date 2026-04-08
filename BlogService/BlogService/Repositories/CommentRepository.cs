using BlogService.Data;
using BlogService.Model;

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
    }
}
