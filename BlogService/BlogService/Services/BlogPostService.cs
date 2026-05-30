using BlogService.Dto;
using BlogService.Model;
using BlogService.Repositories;
using Microsoft.Extensions.Configuration.UserSecrets;

namespace BlogService.Services
{
    public class BlogPostService : BlogPostServiceI
    {
        private readonly BlogRepositoryI repository;
        public BlogPostService(BlogRepositoryI repositoryI) { 
            repository = repositoryI;
        }
        public List<BlogPost> GetAll() { 
            return repository.GetAll();
        }
        public BlogPost Create(BlogPostDto dto, int userId) {
            var blogPost = new BlogPost
            {
                Title = dto.Title,
                Description = dto.Description,
                ImageUrl = dto.ImageUrla,
                CreatedDate = DateTime.UtcNow,
                Likes = new List<int>(),
                UserId=userId
            };
            return repository.Add(blogPost);
        }
        public List<BlogPost> GetPostsByUser(int userId) { 
            return repository.GetByUserId(userId);
        }
    }
}
