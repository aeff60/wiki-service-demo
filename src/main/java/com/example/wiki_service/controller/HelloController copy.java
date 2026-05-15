// package com.example.wiki_service.controller;

// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;


// // RequestParam คือการรับค่าจาก query string เช่น /api/hello?name=Alice
// // PathVariable คือการรับค่าจาก path เช่น /api/hello/Alice
// // import org.springframework.web.bind.annotation.RequestParam;
// // import org.springframework.web.bind.annotation.PathVariable;

// // import java.util.Map;
// import com.example.wiki_service.service.HelloService;


// @RestController
// @RequestMapping("/api")
// public class HelloController {

//     private final HelloService helloService;

//     public HelloController(HelloService helloService) {
//         this.helloService = helloService;
//     }

//     @GetMapping("/hello")
//     public Map<String, String> hello() {
//         return helloService.getHello();
//     }

//     @GetMapping("/health")
//     public Map<String, String> health() {
//         return helloService.getHealth();
//     }

//     @GetMapping("/articles/{id}")
//     public Map<String, String> getArticleById(@PathVariable String id) {
//         return Map.of(
//             "id", id, 
//             "title", "Article" + id,
//             "content", "This is the content of article " + id);
//     }
    
// }
