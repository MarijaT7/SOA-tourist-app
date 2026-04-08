using BlogService.Dto;
using BlogService.Services;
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
        [HttpGet]
        public IActionResult Get()
        {
            return Ok(service.GetAll());
        }

        [HttpPost]
        public IActionResult Create(BlogPostDto dto)
        {
            return Ok(service.Create(dto));
        }
    }
}
