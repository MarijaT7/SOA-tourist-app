using BlogService.Data;
using BlogService.Model;
using Microsoft.EntityFrameworkCore;

namespace BlogService.Repositories
{
    public class BlogRepository: BlogRepositoryI
    {
        private readonly BlogDbContext dbContext;

        public BlogRepository(BlogDbContext dbContext)
        {
            this.dbContext = dbContext;
        }
        public List<BlogPost> GetAll() { 
            return dbContext.BlogPosts.Include(b=>b.Comments).ToList();
        }

        public BlogPost Add(BlogPost blog) { 
            dbContext.BlogPosts.Add(blog);

            dbContext.SaveChanges();
            return blog;
        }

        public BlogPost? GetBlogById(int blogID){
            return dbContext.BlogPosts.FirstOrDefault(b => b.Id == blogID);
        }

        public void Update(BlogPost blog){
            dbContext.BlogPosts.Update(blog);
            dbContext.SaveChanges();
        }
        public List<BlogPost> GetByUserId(int userId)
        {
            return dbContext.BlogPosts.Where(p => p.UserId == userId).ToList();
        }
    }
}
