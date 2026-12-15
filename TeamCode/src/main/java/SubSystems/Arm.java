package SubSystems;


import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;
@Config
public class Arm extends SubsystemBase{
    //pozitiile de inaltime a bratului puse in ticks de encoder,puse aici de forma
    public static int armPosInt=0;
    public static int armPosDown=120;
    public static int armPosUp=600;
    public static double armPower=0.6;
    public static int tolerance=15;

    public static double clawOpen=1.0;
    public static double clawClosed=0.0;

    private Servo yawMotor;//rotatie
    private DcMotorEx pitchMotor;//elevatie
    private Servo clawMotor;

    public enum ArmState{
        INIT,
        PICKUP,
        DEPOZIT
    }

    private ArmState currentArmState=ArmState.INIT;

    public Arm(HardwareMap hwMap){
        this.yawMotor=hwMap.get(Servo.class,"yawMotor");
        this.pitchMotor=hwMap.get(DcMotorEx.class,"pitchMotor");
        this.clawMotor=hwMap.get(Servo.class,"clawMotor");

        pitchMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        //reseteaza encoderul la 0 tickuri cand porneste robotul

        pitchMotor.setTargetPosition(armPosInt);
        pitchMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        pitchMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        //pentru ca bratul sa nu cada atunci cand nu mai primeste putere de la motor
    }

    public void setArmState(ArmState newState){
        this.currentArmState=newState;
    }

    public void setArmTarget(int targetTicks){
        pitchMotor.setTargetPosition(targetTicks);
        pitchMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        pitchMotor.setPower(armPower);
    }

    public void setClawPosition(double pos){
        clawMotor.setPosition(pos);
    }

    @Override
    public void periodic(){
        updateArmState();
    }
    void updateArmState(){
        switch(currentArmState){
            case INIT:
                setClawPosition(clawClosed);
                setArmTarget(armPosInt);
                break;
            case PICKUP:
                setClawPosition(clawClosed);
                setArmTarget(armPosDown);
                while(Math.abs(pitchMotor.getCurrentPosition()-armPosDown)>tolerance){
                    //asteptam
                }
                setClawPosition(clawOpen);
                setClawPosition(clawClosed);
                break;
            case DEPOZIT:
                setArmTarget(armPosUp);
                while(Math.abs(pitchMotor.getCurrentPosition()-armPosUp)>tolerance){
                    //se asteapta pana bratul se ridica la tava
                }
                setClawPosition(clawOpen);
                break;
        }
    }
}
