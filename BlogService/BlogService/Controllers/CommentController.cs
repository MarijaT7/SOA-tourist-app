using BlogService.Dto;
using BlogService.Model;
using BlogService.Repositories;
using BlogService.Services;
using Microsoft.AspNetCore.Mvc;
using System.Diagnostics;
using System.Security.Claims;

namespace BlogService.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class CommentController : ControllerBase
    {
        private readonly CommentServiceI commentServiceI;
        private readonly ActivitySource activitySource;
        public CommentController(CommentServiceI commentService, ActivitySource activitiSource)
        {
            this.commentServiceI = commentService;
            this.activitySource = activitiSource;
        }
        [HttpPost]
        public IActionResult Create(CommentDto dto) {
            using var activity = activitySource.StartActivity("comment-create");
            var username=User.FindFirst("username")?.Value;
            if(username==null) return Unauthorized();
            activity?.SetTag("username", username);
            return Ok(commentServiceI.Create(dto, username));
        }
        [HttpPut("{id}")]
        public IActionResult Update(int id, UpdateCommentDto dto) {

            using var activity = activitySource.StartActivity("comment-update");
            activity?.SetTag("commentId", id);
            var result= commentServiceI.Update(id, dto.Text);
            if(result== null)
                return NotFound();
            return Ok(result);
        }
        [HttpGet("post/{postId}")]
        public IActionResult GetByPost(int postId)
        {
            using var activity = activitySource.StartActivity("comment-get-by-post");
            activity?.SetTag("postId", postId);
            return Ok(commentServiceI.GetByBlogPostId(postId));
        }
    }
}
