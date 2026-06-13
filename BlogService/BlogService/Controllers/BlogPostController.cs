using BlogService.Dto;
using BlogService.Services;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using System.Diagnostics;

namespace BlogService.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class BlogPostController : ControllerBase
    {
        private readonly BlogPostServiceI service;
        private readonly BlogLikeServiceI likeService;
        private readonly ActivitySource activitySource;
        public BlogPostController(BlogPostServiceI service, BlogLikeServiceI likeService, ActivitySource activitySource)
        {
            this.service = service;
            this.likeService = likeService;
            this.activitySource = activitySource;
        }
        [Authorize]
        [HttpGet]
        public IActionResult Get()
        {
            using var activity = activitySource.StartActivity("blog-post-get-all");
            return Ok(service.GetAll());
        }
        [Authorize]
        [HttpPost]
        public IActionResult Create(BlogPostDto dto)
        {
            using var activity = activitySource.StartActivity("blog-post-create");
            var userId = int.Parse(User.FindFirst("user_id")?.Value!);
            activity?.SetTag("userId", userId);
            return Ok(service.Create(dto, userId));
        }
        [HttpGet("likes/{id}")]
        public IActionResult GetLikeCount(int id)
        {
            using var activity = activitySource.StartActivity("blog-post-get-likes");
            activity?.SetTag("postId", id);
            return Ok(likeService.GetLikeCount(id));
        }
        [Authorize]
        [HttpPut("{id}")]
        public IActionResult ToggleLike(int id)
        {
            using var activity = activitySource.StartActivity("blog-post-toggle-like");
            var userId = int.Parse(User.FindFirst("user_id")?.Value!);
            activity?.SetTag("postId", id);
            activity?.SetTag("userId", userId);
            return Ok(likeService.ToggleLike(id, userId));
        }

        [HttpGet("user/{userId}")]
        public IActionResult GetPostsByUser(int userId)
        {
            using var activity = activitySource.StartActivity("blog-post-get-by-user");
            activity?.SetTag("userId", userId);
            var posts = service.GetPostsByUser(userId);

            if (posts == null || !posts.Any())
                return NotFound();

            return Ok(posts);
        }
    }
}
