using BlogService.Model;

namespace BlogService.Services
{
    public interface BlogLikeServiceI
    {
        bool ToggleLike();
        int GetLikeCount();
    }
}
