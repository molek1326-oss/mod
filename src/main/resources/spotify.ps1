param([int]$parent)
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding $false
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$asTask = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
  $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
function Await($op, $type) { $t = $asTask.MakeGenericMethod($type).Invoke($null, @($op)); $t.Wait(-1) | Out-Null; $t.Result }
$mgrType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
$propType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType = WindowsRuntime]
$mgr = Await ($mgrType::RequestAsync()) $mgrType
while (Get-Process -Id $parent -ErrorAction SilentlyContinue) {
  try {
    $s = $mgr.GetSessions() | Where-Object { $_.SourceAppUserModelId -like '*Spotify*' } | Select-Object -First 1
    if ($s) {
      $p = Await ($s.TryGetMediaPropertiesAsync()) $propType
      $t = $s.GetTimelineProperties()
      $playing = [string]$s.GetPlaybackInfo().PlaybackStatus -eq 'Playing'
      $pos = $t.Position.TotalSeconds
      if ($playing) { $pos += ([DateTimeOffset]::Now - $t.LastUpdatedTime).TotalSeconds }
      [Console]::WriteLine("$($p.Artist)`t$($p.Title)`t$pos`t$([int]$playing)")
    } else { [Console]::WriteLine("`t`t0`t0") }
  } catch {}
  Start-Sleep -Milliseconds 700
}
