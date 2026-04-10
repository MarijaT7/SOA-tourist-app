using BlogService.Dto;
using BlogService.Repositories;
using BlogService.Services;
using Microsoft.AspNetCore.Mvc;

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
            return Ok(commentServiceI.Create(dto));
        }
        [HttpPut("{id}")]
        public IActionResult Update(int id, UpdateCommentDto dto) { 
            var result= commentServiceI.Update(id, dto.Text);
            if(result== null)
                return NotFound();
            return Ok(result);
        } 
    }
}
