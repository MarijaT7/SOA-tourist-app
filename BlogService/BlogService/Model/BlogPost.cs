using System.ComponentModel.DataAnnotations;
using System.Collections.Generic;

namespace BlogService.Model
{
    public class BlogPost
    {
        public int Id { get; set; }

        [Required]
        public string Title { get; set; }
        [Required]
        public string Description { get; set; }
        public DateTime CreatedDate { get; set; }
        public string? ImageUrl { get; set; }
        //public int LikesCount { get; set; } = 0;
        public HashSet<int>? Likes { get; set; }
        public List<Comment> Comments { get; set; }
        // dodati userId ko je napravio post
    }
}
