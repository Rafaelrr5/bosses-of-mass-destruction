package net.barribob.boss.mob.ai.goal

import net.barribob.boss.mob.ai.goals.CompositeGoal
import net.minecraft.world.entity.ai.goal.Goal
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.util.*

class TestCompositeGoal {
    @Test
    fun controls_WhenGoalsHaveMultipleControls_ReturnsUnion() {
        val goal1 = StubGoal(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK))
        val goal2 = StubGoal(EnumSet.of(Goal.Flag.TARGET, Goal.Flag.LOOK))
        val compositeGoal = CompositeGoal(goal1, goal2)

        Assertions.assertValueEqual(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.TARGET), compositeGoal.flags)
    }

    class StubGoal(controls: EnumSet<Control>) : Goal() {
        override fun canUse(): Boolean = true

        init {
            this.flags = controls
        }
    }
}