using BlogService.Dto;
using BlogService.Model;
using BlogService.Repositories;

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
        public BlogPost Create(BlogPostDto dto) {
            var blogPost = new BlogPost
            {
                Title = dto.Title,
                Description = dto.Description,
                ImageUrl = dto.ImageUrla,
                CreatedDate = DateTime.UtcNow,
                LikesCount = 0
            };
            return repository.Add(blogPost);
        }
    }
}
