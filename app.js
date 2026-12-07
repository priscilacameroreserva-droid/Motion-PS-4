import * as THREE from 'three';
const $=id=>document.getElementById(id);
let scene,camera,renderer,controller,phoneOrientation={alpha:0,beta:0,gamma:0},phoneActive=false,lastPad=null;
function init3D(){
 const host=$('scene');scene=new THREE.Scene();scene.background=new THREE.Color(0x0b1728);
 camera=new THREE.PerspectiveCamera(38,host.clientWidth/host.clientHeight,.1,100);camera.position.set(0,1.4,5.5);
 renderer=new THREE.WebGLRenderer({antialias:true,alpha:true});renderer.setPixelRatio(Math.min(devicePixelRatio,2));renderer.setSize(host.clientWidth,host.clientHeight);host.appendChild(renderer.domElement);
 scene.add(new THREE.HemisphereLight(0xbdeeff,0x142033,2));
 const key=new THREE.DirectionalLight(0xffffff,2.3);key.position.set(2,4,4);scene.add(key);
 controller=new THREE.Group();scene.add(controller);
 const body=new THREE.Mesh(new THREE.BoxGeometry(2.25,.34,1.12,4,1,2),new THREE.MeshStandardMaterial({color:0x202a39,metalness:.55,roughness:.32}));body.position.y=.1;controller.add(body);
 for(const side of [-1,1]){const grip=new THREE.Mesh(new THREE.CapsuleGeometry(.22,.75,5,12),new THREE.MeshStandardMaterial({color:0x182231,metalness:.3,roughness:.5}));grip.position.set(side*.78,-.27,.13);grip.rotation.z=side*.22;controller.add(grip)}
 const padmat=new THREE.MeshStandardMaterial({color:0x8295aa,metalness:.2});const dpad=new THREE.Mesh(new THREE.BoxGeometry(.43,.07,.13),padmat);dpad.position.set(-.69,.29,.02);controller.add(dpad);const dpad2=new THREE.Mesh(new THREE.BoxGeometry(.13,.07,.43),padmat);dpad2.position.set(-.69,.29,.02);controller.add(dpad2);
 const stickmat=new THREE.MeshStandardMaterial({color:0x080d14,roughness:.8});
 for(const x of [-.36,.36]){const s=new THREE.Mesh(new THREE.CylinderGeometry(.17,.17,.13,24),stickmat);s.position.set(x,.3,.16);controller.add(s)}
 for(const [x,z,c] of [[.73,-.12,0x50e5ff],[.9,.02,0xff6e8b],[.56,.02,0x9c88ff],[.73,.16,0x70efa8]]){const b=new THREE.Mesh(new THREE.SphereGeometry(.075,16,12),new THREE.MeshStandardMaterial({color:c,emissive:c,emissiveIntensity:.25}));b.position.set(x,.31,z);controller.add(b)}
 const bar=new THREE.Mesh(new THREE.BoxGeometry(.42,.035,.12),new THREE.MeshStandardMaterial({color:0x718096}));bar.position.set(0,.3,-.02);controller.add(bar);
 function animate(){requestAnimationFrame(animate);if(phoneActive){controller.rotation.set(THREE.MathUtils.degToRad(phoneOrientation.beta),THREE.MathUtils.degToRad(phoneOrientation.alpha),-THREE.MathUtils.degToRad(phoneOrientation.gamma),'YXZ')}renderer.render(scene,camera)}animate();
 new ResizeObserver(()=>{const w=host.clientWidth,h=host.clientHeight;camera.aspect=w/h;camera.updateProjectionMatrix();renderer.setSize(w,h)}).observe(host);
}
function gamepads(){
 const pads=[...navigator.getGamepads()].filter(Boolean);const pad=pads[0];
 if(!pad){$('status').classList.remove('online');$('status').innerHTML='<i></i> aguardando controle';$('padName').textContent='Nenhum controle detectado';$('padConnection').textContent='Desconectado';$('padIndex').textContent='—';$('pressed').textContent='0';$('axesText').textContent='—';$('buttons').innerHTML='';lastPad=null;return}
 lastPad=pad;$('status').classList.add('online');$('status').innerHTML='<i></i> controle detectado';$('padName').textContent=pad.id;$('padConnection').textContent=pad.connected?'Conectado':'Detectado';$('padIndex').textContent=pad.index;$('pressed').textContent=pad.buttons.filter(b=>b.pressed).length;$('axesText').textContent=pad.axes.map(v=>v.toFixed(2)).join(' · ');
 $('buttons').innerHTML=pad.buttons.map((b,i)=>'<div class="btn-state '+(b.pressed?'on':'')+'">B'+i+'</div>').join('');
 $('motionSource').textContent='Gamepad API: botões/eixos';
}
function poll(){gamepads();requestAnimationFrame(poll)}
$('connect').addEventListener('click',()=>{$('connectHint').textContent='Se o controle já estiver emparelhado, pressione X, Options ou outro botão. O navegador detecta controles pela Gamepad API; não abre uma janela Bluetooth.';if(lastPad)gamepads();else $('connectHint').textContent+=' Ainda não chegou nenhum controle.'});
$('phoneSensor').addEventListener('click',async()=>{
 try{if(typeof DeviceOrientationEvent!=='undefined'&&typeof DeviceOrientationEvent.requestPermission==='function'){const p=await DeviceOrientationEvent.requestPermission();if(p!=='granted')throw new Error('Permissão negada')}
 window.addEventListener('deviceorientation',e=>{phoneOrientation={alpha:e.alpha||0,beta:e.beta||0,gamma:e.gamma||0};$('alpha').textContent=phoneOrientation.alpha.toFixed(1)+'°';$('beta').textContent=phoneOrientation.beta.toFixed(1)+'°';$('gamma').textContent=phoneOrientation.gamma.toFixed(1)+'°';phoneActive=true;$('motionSource').textContent='Sensores do celular';$('sceneHint').textContent='A rotação do modelo agora acompanha o próprio celular, não os sensores internos do DualShock 4.';$('sensorHint').textContent='Sensores do telefone ativos.'},{capture:true});$('sensorHint').textContent='Permissão concedida. Movimente o celular para testar.'}
 catch(e){$('sensorHint').textContent='Não foi possível ativar: '+e.message}
});
init3D();poll();
