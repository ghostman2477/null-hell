package dev.nullhell;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.HttpStatus;

import static dev.nullhell.Campaign.LEVELS;

@Controller
public class GameController {
    private final GameService game;

    GameController(GameService game) {
        this.game = game;
    }

    @GetMapping("/")
    String room() {
        return "room";
    }

    @GetMapping("/desk")
    String desk(Model model) {
        Progress p = game.current();
        model.addAttribute("progress", p);
        model.addAttribute("total", LEVELS.size());
        if (p.finished()) {
            return "summary";
        }
        var level = LEVELS.get(p.index());
        model.addAttribute("level", level);
        if (p.solved()) {
            model.addAttribute("fix", level.fix());
        }
        return "desk";
    }

    @PostMapping("/patch")
    String patch(@RequestParam int index, @RequestParam int choice, RedirectAttributes redirect) {
        String error = game.apply(index, choice);
        if (error != null) {
            redirect.addFlashAttribute("feedback", error);
        }
        return "redirect:/desk";
    }

    @PostMapping("/next")
    String next(@RequestParam int index) {
        game.advance(index);
        return "redirect:/desk";
    }

    @PostMapping("/replay")
    String replay() {
        game.replay();
        return "redirect:/desk";
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    String databaseUnavailable() {
        return "offline";
    }
}
