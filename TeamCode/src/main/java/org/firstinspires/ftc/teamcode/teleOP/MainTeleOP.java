package org.firstinspires.ftc.teamcode.teleOP;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.AprilTagDetector;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.Shovel;
import org.firstinspires.ftc.teamcode.subsystems.Windmill;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;

@TeleOp
public class MainTeleOP extends LinearOpMode {

    final int NORTH_RED_TAG = 35;
    final int SOUTH_RED_TAG = 31;
    final int NORTH_BLUE_TAG = 43;
    final int SOUTH_BLUE_TAG = 39;

    enum SystemState {
        IDLE,
        INTAKE,
        SHOOT,
        REVERSE
    }

    SystemState systemState;

    Drive drive;
    Intake intake;
    Windmill windmill;
    Launcher launcher;
    Shovel shovel;
    AprilTagDetector aprilTagDetector = new AprilTagDetector();

    AprilTagPoseFtc northRedPos;
    AprilTagPoseFtc southRedPos;
    AprilTagPoseFtc northBluePos;
    AprilTagPoseFtc southBluePos;

    @Override
    public void runOpMode() throws InterruptedException {
        drive = new Drive(hardwareMap);
        intake = new Intake(hardwareMap);
        windmill = new Windmill(hardwareMap);
        launcher = new Launcher(hardwareMap);
        shovel = new Shovel(hardwareMap);

        aprilTagDetector.init(hardwareMap, telemetry);
        systemState = SystemState.IDLE;

        double forward;
        double strafe;
        double rotate;

        waitForStart();
        shovel.fold();

        while (opModeIsActive()) {
            aprilTagDetector.update();

            forward = gamepad1.left_stick_y;
            strafe = -gamepad1.left_stick_x;
            rotate = -gamepad1.right_stick_x;
            drive.drive(forward, rotate, strafe);

            if (aprilTagDetector.getTagById(NORTH_RED_TAG) != null) {
                northRedPos = aprilTagDetector.getPos(NORTH_RED_TAG);
                checkShot();
            } else if (aprilTagDetector.getTagById(SOUTH_RED_TAG) != null) {
                southRedPos = aprilTagDetector.getPos(SOUTH_RED_TAG);
                checkShot();
            } else if (aprilTagDetector.getTagById(NORTH_BLUE_TAG) != null) {
                northBluePos = aprilTagDetector.getPos(NORTH_BLUE_TAG);
                checkShot();
            } else if (aprilTagDetector.getTagById(SOUTH_BLUE_TAG) != null) {
                southBluePos = aprilTagDetector.getPos(SOUTH_BLUE_TAG);
                checkShot();
            }

            updateActions();
            launcher.startLauncher();
            updateState();

            telemetry.addData("shooting position", launcher.velocityTable);
            telemetry.addData("launcher current velocity", launcher.getVelocity());
            telemetry.addData("target Velocity", launcher.target_velocity);
            telemetry.addData("is target Velocity", launcher.isTargetVelocity());
            telemetry.addData("shovel Pos", shovel.getPosition());
            telemetry.update();
        }

    }

    public void checkShot() {
        if (northRedPos.y < 50 && northRedPos.y > 45) { // TODO: These values need some tweaking
            launcher.changeVelocity(Launcher.VelocityTable.MID_FAR);
        } else if (northRedPos.y > 41) {
            launcher.changeVelocity(Launcher.VelocityTable.MID_CLOSE);
        } else {
            launcher.changeVelocity(Launcher.VelocityTable.CANNOT_SHOOT);
        }
        launcher.updateTargetVelocity();
    }

    public void updateState() {
        switch (systemState) {
            case IDLE:
                intake.stopIntake();
                intake.stopIntakeWheels();
               // launcher.stopLauncher();
                launcher.idleLauncher();
                windmill.stopWindmill();
                break;
            case INTAKE:
                intake.startIntake();
                intake.startIntakeWheels();
                windmill.stopWindmill();
                //launcher.stopLauncher();
                launcher.idleLauncher();
                break;
//            case SHOOT:
//                launcher.startLauncher();
//                if (launcher.isTargetVelocity()) {
//                    windmill.startWindmill();
//                }
//                else {
//                    windmill.stopWindmill();
//                }
//                break;
            case REVERSE:
                intake.intakeReverse();
                //launcher.stopLauncher();
                launcher.idleLauncher();
                break;
        }
    }

    public void updateActions() {
        if (gamepad1.rightBumperWasPressed()) {
            systemState = SystemState.INTAKE;
        }
        if (gamepad1.left_trigger > 0.1) {
            windmill.startWindmill();
        } else {
            windmill.stopWindmill();
        }
        if (gamepad1.bWasPressed()) {
            systemState = SystemState.IDLE;
        }
        if (gamepad1.xWasPressed()) {
            systemState = SystemState.REVERSE;
        }

        if (gamepad1.rightTriggerWasPressed()) {
            shovel.toggle();
        }

        if (gamepad1.yWasPressed()) {
            windmill.toggleKicker();
        }
    }
}
