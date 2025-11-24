import java.util.List;

public class BattleSimulator {
    
    public static String simulateBattle(Hero hero, List<Enemy> enemies) {
        StringBuilder log = new StringBuilder();
        
        log.append("Simulasi dimulai!\n");
        
        // Setup phase
        log.append("=== SETUP ===\n");
        log.append("Team A:\n");
        log.append("- Player(name=").append(hero.getName())
          .append(", HP=").append(hero.getHp()).append("/").append(hero.getMaxHp())
          .append(", AP=").append(hero.getAp())
          .append(", Lv=").append(hero.getLevel())
          .append(", Strategy=LevelScaled(r^2/level))\n");
        
        log.append("  Skills: [");
        for (int i = 0; i < hero.getSkills().size(); i++) {
            Skill skill = hero.getSkills().get(i);
            log.append(skill.getName()).append("(x").append(skill.getMultiplier()).append(")");
            if (i < hero.getSkills().size() - 1) {
                log.append(", ");
            }
        }
        log.append("]\n");
        
        log.append("  Effects: [");
        for (int i = 0; i < hero.getEffects().size(); i++) {
            Effect effect = hero.getEffects().get(i);
            log.append(effect.getName()).append("(")
              .append(effect.getValue() > 0 ? "+" : "")
              .append(effect.getValue())
              .append(effect.getName().equals("Shield") ? " dmg" : " HP")
              .append(", ").append(effect.getDuration()).append(" turns)");
            if (i < hero.getEffects().size() - 1) {
                log.append(", ");
            }
        }
        log.append("]\n");
        
        log.append("Team B:\n");
        for (Enemy enemy : enemies) {
            if (enemy.isBoss()) {
                log.append("- BossMonster(name=");
            } else {
                log.append("- Monster(name=");
            }
            log.append(enemy.getName())
               .append(", HP=").append(enemy.getHp()).append("/").append(enemy.getMaxHp())
               .append(", AP=").append(enemy.getAp())
               .append(", Threat=").append(enemy.getThreat()).append(")\n");
        }

        int baseDamage = hero.getAp() + (hero.getLevel() * hero.getLevel());
        log.append("\nDamage rules:\n");
        log.append("- Player base damage = AP + Lv^2 = ")
           .append(hero.getAp()).append(" + ").append(hero.getLevel()).append("^2 = ")
           .append(baseDamage).append("\n");
        
        // Battle loop
        int turn = 1;
        boolean battleEnded = false;
        
        // Buat copy untuk simulasi
        Hero simHero = new Hero(hero.getName(), hero.getLevel(), hero.getHp(), hero.getAp());
        for (Skill skill : hero.getSkills()) {
            simHero.addSkill(skill);
        }
        for (Effect effect : hero.getEffects()) {
            simHero.addEffect(new Effect(effect.getName(), effect.getDuration(), effect.getValue()));
        }
        
        List<Enemy> simEnemies = new java.util.ArrayList<>();
        for (Enemy enemy : enemies) {
            Enemy simEnemy = new Enemy(enemy.getName(), enemy.getHp(), enemy.getAp(), enemy.getThreat(), enemy.isBoss());
            simEnemies.add(simEnemy);
        }
        
        while (!battleEnded && turn <= 10) {
            log.append("\n=== TURN ").append(turn).append(" ===\n");
            
            // Apply start of turn effects
            boolean hasActiveEffects = false;
            StringBuilder effectsLog = new StringBuilder();
            for (Effect effect : simHero.getEffects()) {
                if (effect.getDuration() > 0) {
                    effectsLog.append(effect.getName()).append("(active, ").append(effect.getDuration()).append("), ");
                    hasActiveEffects = true;
                }
            }
            
            if (hasActiveEffects) {
                log.append("[Start Effects] Player: ").append(effectsLog.substring(0, effectsLog.length() - 2)).append("\n");
            }
            
            // Player attack phase
            Skill currentSkill = simHero.getSkills().isEmpty() ? null : simHero.getSkills().get(0);
            int playerDamage = currentSkill != null ? 
                (int)(baseDamage * currentSkill.getMultiplier()) : baseDamage;
                
            // Target selection - attack enemy pertama yang masih hidup
            Enemy target = null;
            for (Enemy enemy : simEnemies) {
                if (enemy.getHp() > 0) {
                    target = enemy;
                    break;
                }
            }
            
            if (target != null) {
                int targetInitialHP = target.getHp();
                target.setHp(target.getHp() - playerDamage);
                if (target.getHp() < 0) target.setHp(0);
                
                log.append("[Team A] Player -> ").append(target.getName())
                   .append(" (").append(currentSkill != null ? currentSkill.getName() : "Normal Attack")
                   .append("): ").append(playerDamage).append(" dmg\n");
                log.append("[").append(target.getName()).append(" HP: ")
                   .append(targetInitialHP).append(" -> ").append(target.getHp()).append("]\n");
                
                if (target.getHp() <= 0) {
                    log.append("[").append(target.getName()).append(" DEFEATED!]\n");
                }
            }
            
            // PERBAIKAN: Cek kemenangan SETELAH player attack
            boolean allEnemiesDead = true;
            for (Enemy enemy : simEnemies) {
                if (enemy.getHp() > 0) {
                    allEnemiesDead = false;
                    break;
                }
            }
            
            if (allEnemiesDead) {
                log.append("\n=== BATTLE RESULT ===\n");
                log.append(" HERO MENANG! Semua enemy dikalahkan!\n");
                log.append("Sisa HP Hero: ").append(simHero.getHp()).append("/").append(simHero.getMaxHp()).append(" HP\n");
                battleEnded = true;
                break;
            }
            
            // Enemy attack phase
            boolean heroDefeated = false;
            for (Enemy enemy : simEnemies) {
                if (enemy.getHp() > 0) {
                    int enemyDamage = enemy.getAp();
                    int shieldReduction = 0;
                    
                    for (Effect effect : simHero.getEffects()) {
                        if (effect.getName().equals("Shield") && effect.getDuration() > 0) {
                            shieldReduction += Math.abs(effect.getValue());
                        }
                    }
                    
                    int actualEnemyDamage = Math.max(0, enemyDamage - shieldReduction);
                    int playerInitialHP = simHero.getHp();
                    simHero.setHp(simHero.getHp() - actualEnemyDamage);
                    if (simHero.getHp() < 0) simHero.setHp(0);
                    
                    log.append("[Team B] ").append(enemy.getName()).append(" -> Player")
                       .append(" (Normal hit ").append(enemyDamage).append(", Shield -").append(shieldReduction)
                       .append("): ").append(actualEnemyDamage).append(" dmg\n");
                    log.append("[Player HP: ").append(playerInitialHP).append(" -> ").append(simHero.getHp()).append("]\n");
                    
                    if (simHero.getHp() <= 0) {
                        log.append("[Player DEFEATED!]\n");
                        heroDefeated = true;
                        break;
                    }
                }
            }
            
            // PERBAIKAN: Cek kemenangan SETELAH enemy attack
            if (heroDefeated) {
                log.append("\n=== BATTLE RESULT ===\n");
                log.append("ENEMY MENANG! Hero telah dikalahkan!\n");
                
                // Cari enemy yang masih hidup untuk tampilkan sebagai pemenang
                StringBuilder survivingEnemies = new StringBuilder();
                for (Enemy enemy : simEnemies) {
                    if (enemy.getHp() > 0) {
                        if (survivingEnemies.length() > 0) {
                            survivingEnemies.append(", ");
                        }
                        survivingEnemies.append(enemy.getName()).append(" (").append(enemy.getHp()).append("/").append(enemy.getMaxHp()).append(" HP)");
                    }
                }
                
                if (survivingEnemies.length() > 0) {
                    log.append("Enemy yang bertahan: ").append(survivingEnemies.toString()).append("\n");
                }
                
                battleEnded = true;
                break;
            }
            
            // End of turn effects (Regen)
            int regenAmount = 0;
            for (Effect effect : simHero.getEffects()) {
                if (effect.getName().equals("Regen") && effect.getDuration() > 0) {
                    regenAmount += effect.getValue();
                }
            }
            
            if (regenAmount > 0) {
                int playerInitialHP = simHero.getHp();
                simHero.setHp(simHero.getHp() + regenAmount);
                if (simHero.getHp() > simHero.getMaxHp()) {
                    simHero.setHp(simHero.getMaxHp());
                }
                log.append("[End Effects] Player Regen: +").append(regenAmount)
                   .append(" HP => ").append(simHero.getHp());
                   
                int shieldTurns = 0;
                for (Effect effect : simHero.getEffects()) {
                    if (effect.getName().equals("Shield") && effect.getDuration() > 0) {
                        shieldTurns = effect.getDuration();
                        break;
                    }
                }
                if (shieldTurns > 0) {
                    log.append(" ; Shield remaining: ").append(shieldTurns).append(" turns");
                }
                log.append("\n");
            } else {
                int shieldTurns = 0;
                for (Effect effect : simHero.getEffects()) {
                    if (effect.getName().equals("Shield") && effect.getDuration() > 0) {
                        shieldTurns = effect.getDuration();
                        break;
                    }
                }
                if (shieldTurns > 0) {
                    log.append("[End Effects] Shield remaining: ").append(shieldTurns).append(" turns\n");
                }
            }
            
            // Update effect durations
            for (Effect effect : simHero.getEffects()) {
                if (effect.getDuration() > 0) {
                    effect.setDuration(effect.getDuration() - 1);
                }
            }
            
            turn++;
        }
        
        // PERBAIKAN: Jika battle tidak selesai dalam 10 turns
        if (!battleEnded) {
            log.append("\n=== BATTLE RESULT ===\n");
            log.append("BATTLE DRAW! Pertempuran terlalu lama!\n");
            log.append("Sisa HP Hero: ").append(simHero.getHp()).append("/").append(simHero.getMaxHp()).append(" HP\n");
            
            // Tampilkan sisa HP enemy yang masih hidup
            boolean hasSurvivingEnemies = false;
            for (Enemy enemy : simEnemies) {
                if (enemy.getHp() > 0) {
                    if (!hasSurvivingEnemies) {
                        log.append("Sisa HP Enemy:\n");
                        hasSurvivingEnemies = true;
                    }
                    log.append("- ").append(enemy.getName()).append(": ").append(enemy.getHp()).append("/").append(enemy.getMaxHp()).append(" HP\n");
                }
            }
        }
        
        // Tampilkan status akhir
        log.append("\n=== FINAL STATUS ===\n");
        log.append("Player: ").append(simHero.getHp()).append("/").append(simHero.getMaxHp()).append(" HP\n");
        for (Enemy enemy : simEnemies) {
            log.append(enemy.getName()).append(": ").append(enemy.getHp()).append("/").append(enemy.getMaxHp()).append(" HP\n");
        }
        
        return log.toString();
    }
}