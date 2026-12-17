# Pass versus fail system timeline

The external probe and `ProdLikeService` under `com.example.projectionprobe` retain an active MediaProjection entry after HOME and direct SonoStar during the recorded quick gates. Their logs do not show `onStop`.

`ProbeLikeProjectionService` under `com.example.usgandroidapp` starts and receives frames, then the package's MediaProjection entry becomes null after HOME. The service PID survives. The first observed destructive event is the MediaProjection stop callback; application cleanup follows it.

The earliest controlled divergence is package/application environment: identical minimal probe logic passes under the probe package but fails under the production package.
