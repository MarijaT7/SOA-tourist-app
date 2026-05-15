using BlogService.Dto;
using BlogService.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace BlogService.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class BlogPostController : ControllerBase
    {
        private readonly BlogPostServiceI service;
        private readonly BlogLikeServiceI likeService;

        public BlogPostController(BlogPostServiceI service, BlogLikeServiceI likeService)
        {
            this.service = service;
            this.likeService = likeService;
        }
        [Authorize]
        [HttpGet]
        public IActionResult Get()
        {
            return Ok(service.GetAll());
        }
        [Authorize]
        [HttpPost]
        public IActionResult Create(BlogPostDto dto)
        {
            var userId = int.Parse(User.FindFirst("user_id")?.Value!);
            return Ok(service.Create(dto, userId));
        }
        [HttpGet("likes/{id}")]
        public IActionResult GetLikeCount(int id)
        {
            return Ok(likeService.GetLikeCount(id));
        }
        [Authorize]
        [HttpPut("{id}")]
        public IActionResult ToggleLike(int id)
        {
            var userId = int.Parse(User.FindFirst("user_id")?.Value!);
            return Ok(likeService.ToggleLike(id, userId));
        }

        [HttpGet("user/{userId}")]
        public IActionResult GetPostsByUser(int userId)
        {
            var posts = service.GetPostsByUser(userId);

            if (posts == null || !posts.Any())
                return NotFound();

            return Ok(posts);
        }
    }
}
