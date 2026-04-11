using BlogService.Model;

namespace BlogService.Services
{
    public interface BlogLikeServiceI
    {
        bool ToggleLike(int blogID, int userID);
        int GetLikeCount(int blogID);
    }
}
