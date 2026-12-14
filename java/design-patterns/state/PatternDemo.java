public class PatternDemo {

  enum Mode {
    STOPPED {
      Mode play() {
        return PLAYING;
      }
    },
    PLAYING {
      Mode pause() {
        return PAUSED;
      }
    },
    PAUSED {
      Mode play() {
        return PLAYING;
      }
    };

    Mode play() {
      return this;
    }

    Mode pause() {
      return this;
    }

    Mode stop() {
      return STOPPED;
    }
  }

  static class Player {

    private Mode mode = Mode.STOPPED;

    Mode play() {
      return (mode = mode.play());
    }

    Mode pause() {
      return (mode = mode.pause());
    }

    Mode stop() {
      return (mode = mode.stop());
    }
  }

  public static void main(String[] args) {
    var player = new Player();
    System.out.println(
      player.play() +
        " / " +
        player.pause() +
        " / " +
        player.pause() +
        " / " +
        player.stop()
    );
  }
}
