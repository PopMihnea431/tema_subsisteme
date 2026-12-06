package SubSystems;

import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.robotcontroller.external.samples.externalhardware.RobotHardware;

public class Arm extends SubsystemBase {
    private final RobotHardware
    public enum ArmState{
        Init,
        PickUp,
        Depozit
    }
}
