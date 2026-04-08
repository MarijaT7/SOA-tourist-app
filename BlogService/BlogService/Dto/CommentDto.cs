namespace BlogService.Dto
{
    public class CommentDto
    {
        public string Username { get; set; }
        public string Text { get; set; }
        public int BlogPostId { get; set; }
    }
}
