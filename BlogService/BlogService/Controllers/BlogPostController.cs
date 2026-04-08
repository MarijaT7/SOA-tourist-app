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
        public BlogPostController(BlogPostServiceI service)
        {
            this.service = service;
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
            return Ok(service.Create(dto));
        }
    }
}
