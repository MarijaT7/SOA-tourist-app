using BlogService.Data;
using BlogService.Repositories;
using BlogService.Services;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using System.Diagnostics;
using System.Text;
using OpenTelemetry.Resources;
using OpenTelemetry.Trace;

var builder = WebApplication.CreateBuilder(args);
var jwtSettings = builder.Configuration.GetSection("Jwt");

builder.Services.AddAuthentication(options =>
{
    options.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
    options.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
})
    .AddJwtBearer(options =>
    {
        options.TokenValidationParameters = new TokenValidationParameters
        {
            ValidateIssuer = true,
            ValidateAudience = false,
            ValidateLifetime = true,
            ValidateIssuerSigningKey = true,

            ValidIssuer = jwtSettings["Issuer"],
            //ValidAudience = jwtSettings["Audience"],
            IssuerSigningKey = new SymmetricSecurityKey(
                Encoding.UTF8.GetBytes(jwtSettings["Key"]))
        };
    });

// Add services to the container.
var jaegerEndpoint = Environment.GetEnvironmentVariable("JAEGER_ENDPOINT");
builder.Services.AddSingleton(new ActivitySource("blog-service"));
builder.Services.AddOpenTelemetry()
    .WithTracing(tracerBuilder =>
    {
        tracerBuilder
            .SetResourceBuilder(ResourceBuilder.CreateDefault().AddService("blog-service"))
            .AddAspNetCoreInstrumentation()
            .AddSource("blog-service");

        if (!string.IsNullOrEmpty(jaegerEndpoint))
        {
         
            tracerBuilder.AddOtlpExporter(o => {
                o.Endpoint = new Uri(jaegerEndpoint);
                o.Protocol = OpenTelemetry.Exporter.OtlpExportProtocol.HttpProtobuf; 
            });
        }
        else
        {
            // upisuje trace-ove u konzolu (može se preusmeriti u fajl preko Dockera)
            tracerBuilder.AddConsoleExporter();
        }
    });


builder.Services.AddControllers()
    .AddJsonOptions(options=>
    { 
        options.JsonSerializerOptions.ReferenceHandler=
        System.Text.Json.Serialization.ReferenceHandler.IgnoreCycles;
    });
// Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

builder.Services.AddDbContext<BlogDbContext>(options => options.UseNpgsql(builder.Configuration.GetConnectionString("DefaultConnection")));

builder.Services.AddScoped<BlogRepositoryI, BlogRepository>();
builder.Services.AddScoped<CommentRepoI, CommentRepository>();
builder.Services.AddScoped<BlogLikeServiceI, BlogLikeService>();
builder.Services.AddScoped<BlogPostServiceI, BlogPostService>();
builder.Services.AddScoped<CommentServiceI, CommentService>();

var app = builder.Build();
using (var scope = app.Services.CreateScope())
{
    var db = scope.ServiceProvider.GetRequiredService<BlogDbContext>();
    db.Database.Migrate();
}

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();

app.UseAuthentication();

app.UseAuthorization();

app.MapControllers();

app.Run();
