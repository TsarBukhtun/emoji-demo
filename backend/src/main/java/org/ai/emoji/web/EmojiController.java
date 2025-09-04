package org.ai.emoji.web;

import org.ai.emoji.service.EmojiService;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
class EmojiController {
    @Autowired
    EmojiService emojiService;

    @GetMapping("/public/api/emojiCategories")
    List<?> getCategories() {
        return emojiService.getCategories();
    }

    @GetMapping("/public/api/emojiGroups")
    List<?> getGroups() {
        return emojiService.getGroups();
    }

    @GetMapping("/public/api/search")
    List<?> publicSearch(@RequestParam(required = false) String category,
                         @RequestParam(required = false) String group,
                         @RequestParam(required = false) String search) {
        return emojiService.searchEmojis(category, group, search, null, false);
    }

//    @PostMapping("/api/likeEmoji")
//    void likeEmoji(@AuthenticationPrincipal(errorOnInvalidType = true) OidcUser oidcUser, @RequestBody Set<String> htmlCodes) {
//        emojiService.likeEmoji(oidcUser.getEmail(), htmlCodes, true);
//    }
//
//    @PostMapping("/api/unLikeEmoji")
//    void unLikeEmoji(@AuthenticationPrincipal(errorOnInvalidType = true) OidcUser oidcUser, @RequestBody Set<String> htmlCodes) {
//        emojiService.likeEmoji(oidcUser.getEmail(), htmlCodes, false);
//    }
//
//    @GetMapping("/api/search")
//    List<?> userSearch(@AuthenticationPrincipal(errorOnInvalidType = true) OidcUser oidcUser,
//                       @RequestParam(required = false) String category,
//                       @RequestParam(required = false) String group,
//                       @RequestParam(required = false) String search,
//                       @RequestParam(required = false) Boolean liked) {
//        return emojiService.searchEmojis(category, group, search, oidcUser.getEmail(), Boolean.TRUE.equals(liked));
//    }
//
//    @GetMapping("/api/me")
//    Me me(@AuthenticationPrincipal(errorOnInvalidType = true) OidcUser oidcUser) {
//        return new Me(oidcUser.getNickName(), oidcUser.getEmail());
//    }

    record Me(String nickName, String email) {}
}