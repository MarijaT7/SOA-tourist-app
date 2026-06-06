using BlogService.Dto;
using BlogService.Model;
using BlogService.Repositories;
using BlogService.Services;
using Microsoft.AspNetCore.Mvc;
using System.Security.Claims;

namespace BlogService.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class CommentController : ControllerBase
    {
        private readonly CommentServiceI commentServiceI;

        public CommentController(CommentServiceI commentService)
        {
            this.commentServiceI = commentService;
        }
        [HttpPost]
        public IActionResult Create(CommentDto dto) {
            var username=User.FindFirst("username")?.Value;
            if(username==null) return Unauthorized();

            return Ok(commentServiceI.Create(dto, username));
        }
        [HttpPut("{id}")]
        public IActionResult Update(int id, UpdateCommentDto dto) { 
            var result= commentServiceI.Update(id, dto.Text);
            if(result== null)
                return NotFound();
            return Ok(result);
        }
        [HttpGet("post/{postId}")]
        public IActionResult GetByPost(int postId)
        {
            return Ok(commentServiceI.GetByBlogPostId(postId));
        }
    }
}
