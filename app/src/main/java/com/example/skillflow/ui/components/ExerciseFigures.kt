package com.example.skillflow.ui.components

/**
 * Exercise figures. A frame is "anchor x y" followed by 13 joint angles in degrees (0 = right, 90 = up):
 * arm, second arm, torso, leg, second leg, head and an optional hand. The anchor joint stays in place.
 * H hand, A ankle, P hip. Figures are drawn for the right side and mirrored for the left one.
 */
internal val exerciseFigures: Map<String, ExerciseFigure> = mapOf(
    "shoulder_circles" to ExerciseFigure(
        listOf(
            "P 0 87 270 120 270 120 270 270 270 270 0 270 270 0 90",
            "P 0 87 150 0 150 0 270 270 270 270 0 270 270 0 90",
            "P 0 87 30 -120 30 -120 270 270 270 270 0 270 270 0 90",
            "P 0 87 -90 -240 -90 -240 270 270 270 270 0 270 270 0 90"
        ), accent = Limb.ARM, loop = true
    ),
    "shoulder_front" to ExerciseFigure(
        listOf(
            "P 0 87 270 270 270 270 270 270 270 270 0 270 270 0 90",
            "P 0 87 150 150 150 150 270 270 270 270 0 270 270 0 90",
            "P 0 87 30 30 30 30 270 270 270 270 0 270 270 0 90",
            "P 0 87 -90 -90 -90 -90 270 270 270 270 0 270 270 0 90"
        ), accent = Limb.ARM, loop = true
    ),
    "shoulder_back" to ExerciseFigure(
        listOf(
            "P 0 87 270 270 270 270 270 270 270 270 0 270 270 0 90",
            "P 0 87 390 390 390 390 270 270 270 270 0 270 270 0 90",
            "P 0 87 510 510 510 510 270 270 270 270 0 270 270 0 90",
            "P 0 87 630 630 630 630 270 270 270 270 0 270 270 0 90"
        ), accent = Limb.ARM, loop = true
    ),
    "wrist_circles" to ExerciseFigure(
        listOf(
            "P 0 87 290 10 290 10 270 270 270 270 0 270 270 0 90 0",
            "P 0 87 290 10 290 10 270 270 270 270 0 270 270 0 90 120",
            "P 0 87 290 10 290 10 270 270 270 270 0 270 270 0 90 240",
            "P 0 87 290 10 290 10 270 270 270 270 0 270 270 0 90 360"
        ), accent = Limb.HAND, loop = true
    ),
    "wrist_rocks" to ExerciseFigure(
        listOf(
            "H 50 0 271 271 271 271 555 555 274 180 180 274 180 180 375",
            "H 50 0 251 251 251 251 551 551 249 180 180 249 180 180 371"
        ), accent = Limb.ARM
    ),
    "wrist_mobility" to ExerciseFigure(
        listOf(
            "H 50 0 271 271 271 271 555 555 274 180 180 274 180 180 375",
            "H 50 0 251 251 251 251 551 551 249 180 180 249 180 180 371"
        ), accent = Limb.ARM
    ),
    "scap_pushups" to ExerciseFigure(
        listOf(
            "H 0 0 274 274 274 274 567 553 201 201 280 201 201 280 380",
            "H 0 0 274 274 274 274 553 567 201 201 280 201 201 280 380"
        ), accent = Limb.ARM
    ),
    "inchworms" to ExerciseFigure(
        listOf(
            "P -4 86 339 257 339 257 490 470 281 264 0 281 264 0 300",
            "P 14 85 333 255 333 255 494 482 268 252 0 268 252 0 308",
            "P 33 79 278 278 278 278 518 518 256 237 0 256 237 0 338",
            "P 57 64 277 277 277 277 535 535 227 227 0 227 227 0 355",
            "P 76 42 276 276 276 276 558 558 204 204 -75 204 204 -75 378"
        )
    ),
    "hip_circles" to ExerciseFigure(
        listOf(
            "P -9 86 230 304 318 248 274 274 266 266 200 286 286 340 90",
            "P 0 87 226 298 314 242 270 270 260 260 200 280 280 340 85",
            "P 9 86 222 292 310 236 266 266 254 254 200 274 274 340 81",
            "P 0 84 226 298 314 242 270 270 248 271 200 292 269 340 85",
            "P -9 86 230 304 318 248 274 274 266 266 200 286 286 340 90"
        ), loop = true
    ),
    "standing_hip_circles_light" to ExerciseFigure(
        listOf(
            "P -9 86 230 304 318 248 274 274 266 266 200 286 286 340 90",
            "P 0 87 226 298 314 242 270 270 260 260 200 280 280 340 85",
            "P 9 86 222 292 310 236 266 266 254 254 200 274 274 340 81",
            "P 0 84 226 298 314 242 270 270 248 271 200 292 269 340 85",
            "P -9 86 230 304 318 248 274 274 266 266 200 286 286 340 90"
        ), loop = true
    ),
    "leg_raise" to ExerciseFigure(
        listOf(
            "P 0 8 286 286 286 286 258 246 20 20 60 2 2 60 72",
            "P 0 8 286 286 286 286 258 246 2 2 60 2 2 60 72",
            "P 0 8 286 286 286 286 258 246 2 2 60 20 20 60 72"
        ), accent = Limb.LEG
    ),
    "front_swings" to ExerciseFigure(
        listOf(
            "P 0 87 241 319 241 319 270 270 250 250 340 270 270 0 90",
            "P 0 87 241 319 241 319 270 270 345 345 425 270 270 0 90"
        ), accent = Limb.LEG
    ),
    "back_swings" to ExerciseFigure(
        listOf(
            "P 0 87 241 319 241 319 270 270 272 272 362 270 270 0 90",
            "P 0 87 241 319 241 319 270 270 222 222 292 270 270 0 90"
        ), accent = Limb.LEG
    ),
    "side_swings" to ExerciseFigure(
        listOf(
            "P 0 87 228 302 317 246 273 273 290 290 320 268 268 200 90",
            "P 0 87 228 302 317 246 273 273 325 325 355 268 268 200 90"
        ), accent = Limb.LEG
    ),
    "leg_hold_side" to ExerciseFigure(
        listOf(
            "P 0 87 228 302 317 246 273 273 312 312 342 268 268 200 90",
            "P 0 87 228 302 317 246 273 273 318 318 348 268 268 200 90"
        ), accent = Limb.LEG
    ),
    "leg_hold_front" to ExerciseFigure(
        listOf(
            "P 0 87 241 319 241 319 270 270 336 336 411 270 270 0 90",
            "P 0 87 241 319 241 319 270 270 342 342 417 270 270 0 90"
        ), accent = Limb.LEG
    ),
    "leg_hold_back" to ExerciseFigure(
        listOf(
            "P 0 87 241 319 241 319 270 270 240 240 300 270 270 0 90",
            "P 0 87 241 319 241 319 270 270 234 234 294 270 270 0 90"
        ), accent = Limb.LEG
    ),
    "deep_squat" to ExerciseFigure(
        listOf(
            "P -26 25 300 12 300 12 244 232 386 254 0 386 254 0 74",
            "P -23 25 300 12 300 12 244 232 384 249 0 384 249 0 74"
        )
    ),
    "deep_squat_hold" to ExerciseFigure(
        listOf(
            "P -26 25 300 12 300 12 244 232 386 254 0 386 254 0 74",
            "P -23 25 300 12 300 12 244 232 384 249 0 384 249 0 74"
        )
    ),
    "breathing" to ExerciseFigure(
        listOf(
            "P 0 9 184 184 184 184 182 182 131 244 180 131 244 180 2",
            "P 0 9 184 184 184 184 171 193 131 244 180 131 244 180 2"
        )
    ),
    "cat_cow" to ExerciseFigure(
        listOf(
            "H 50 0 271 271 271 271 576 536 270 180 180 270 180 180 6",
            "H 50 0 272 272 272 272 532 580 270 180 180 270 180 180 6"
        )
    ),
    "advanced_tuck_planche" to ExerciseFigure(
        listOf(
            "H 0 1 247 247 247 247 184 176 318 186 172 318 186 172 15",
            "H 0 1 244 244 244 244 184 176 306 180 166 306 180 166 15"
        ), accent = Limb.ARM
    ),
    "tuck_open_toes" to ExerciseFigure(
        listOf(
            "H 0 1 246 246 246 246 184 176 335 220 285 335 220 285 15",
            "H 0 1 246 246 246 246 184 176 304 193 285 304 193 285 15",
            "H 0 1 245 245 245 245 184 176 270 183 285 270 183 285 15"
        ), accent = Limb.ARM
    ),
    "free_oahs_right" to ExerciseFigure(
        listOf(
            "H 0 0 280 260 12 2 450 450 122 122 122 58 58 58 270",
            "H 0 0 277 257 4 2 451 451 122 122 122 58 58 58 271"
        ), accent = Limb.ARM
    ),
    "finger_oahs_right" to ExerciseFigure(
        listOf(
            "H 0 0 280 260 305 305 450 450 122 122 122 58 58 58 270",
            "H 0 0 277 257 303 303 451 451 122 122 122 58 58 58 271"
        ), accent = Limb.ARM
    ),
    "wall_finger_oahs_left" to ExerciseFigure(
        listOf(
            "H 0 0 280 260 305 305 450 450 97 97 97 83 83 83 270",
            "H 0 0 277 257 303 303 451 451 97 97 97 83 83 83 271"
        ), accent = Limb.ARM
    ),
    "wall_weight_shift_left" to ExerciseFigure(
        listOf(
            "P 1 112 247 247 289 289 451 451 100 100 100 80 80 80 270",
            "P -13 111 287 256 308 308 439 439 100 100 100 80 80 80 258"
        ), accent = Limb.ARM
    ),
    "straddle_leg_raise" to ExerciseFigure(
        listOf(
            "P 0 8 300 258 300 258 248 236 2 2 60 2 2 60 62",
            "P 0 8 300 258 300 258 248 236 17 17 60 17 17 60 62"
        ), accent = Limb.LEG
    ),
    "compression" to ExerciseFigure(
        listOf(
            "P 0 8 316 258 316 258 238 226 2 2 60 2 2 60 52",
            "P 0 8 316 258 316 258 238 226 20 20 60 20 20 60 52"
        ), accent = Limb.LEG
    ),
    "v_sit" to ExerciseFigure(
        listOf(
            "H 0 5 269 269 269 269 276 292 38 38 68 38 38 68 104",
            "H 0 6 268 268 268 268 276 292 44 44 74 44 44 74 104"
        ), accent = Limb.LEG
    ),
    "l_sit_leg_lifts" to ExerciseFigure(
        listOf(
            "H 0 3 270 270 270 270 268 284 2 2 32 2 2 32 96",
            "H 0 4 269 269 269 269 274 290 26 26 56 26 26 56 102"
        ), accent = Limb.LEG
    ),
    "press_lean" to ExerciseFigure(
        listOf(
            "H 0 0 279 279 279 279 604 620 3 3 33 3 3 33 432",
            "H 0 0 252 252 252 252 570 586 12 12 42 12 12 42 398"
        ), accent = Limb.ARM
    ),
    "press_pause_seated" to ExerciseFigure(
        listOf(
            "H 0 0 254 254 254 254 574 590 10 10 40 10 10 40 402",
            "H 0 0 251 251 251 251 568 584 13 13 43 13 13 43 396"
        ), accent = Limb.ARM
    ),
    "wall_handstand" to ExerciseFigure(
        listOf(
            "H 0 0 269 269 269 269 450 450 88 88 60 88 88 60 285",
            "H 0 0 269 269 269 269 449 449 88 88 60 88 88 60 284"
        ), accent = Limb.ARM, wall = 17f
    ),
    "free_hspu" to ExerciseFigure(
        listOf(
            "H 0 0 270 270 270 270 450 450 90 90 90 90 90 90 285",
            "H 0 0 191 306 191 306 454 454 88 89 90 88 89 90 289"
        ), accent = Limb.ARM
    ),
    "pike_pushup_floor" to ExerciseFigure(
        listOf(
            "H 37 0 292 292 292 292 508 508 242 242 285 242 242 285 300",
            "H 37 0 285 335 285 335 492 492 260 227 285 260 227 285 284"
        ), accent = Limb.ARM
    ),
    "front_lunge" to ExerciseFigure(
        listOf(
            "A 44 3 266 313 266 313 270 270 339 274 0 214 214 300 90",
            "A 44 3 266 313 266 313 270 270 350 263 0 207 207 300 90"
        ), accent = Limb.SECOND_LEG
    ),
    "front_split_supported" to ExerciseFigure(
        listOf(
            "P 0 34 284 284 284 284 268 268 339 339 60 200 200 200 88",
            "P 0 27 257 314 257 314 268 268 344 344 60 195 195 200 88"
        ), accent = Limb.LEG, support = 16f to 30f
    ),
    "standing_side_shift" to ExerciseFigure(
        listOf(
            "P -20 66 226 298 314 242 270 270 211 281 200 317 317 340 90",
            "P 0 70 226 298 314 242 270 270 223 246 200 317 294 340 90",
            "P 20 66 226 298 314 242 270 270 223 223 200 329 259 340 90"
        )
    ),
    "middle_split_supported" to ExerciseFigure(
        listOf(
            "P 0 34 249 273 291 267 270 270 201 201 120 339 339 60 90",
            "P 0 27 230 290 310 250 270 270 196 196 120 344 344 60 90"
        ), support = 0f to 30f
    ),
    "active_split" to ExerciseFigure(
        listOf(
            "P 0 8 248 248 292 292 270 270 12 12 52 178 178 140 90",
            "P 0 8 248 248 292 292 270 270 18 18 58 178 178 140 90"
        ), accent = Limb.LEG
    ),
    "shoulder_mobility" to ExerciseFigure(
        listOf(
            "P 0 87 0 0 0 0 270 270 270 270 0 270 270 0 90",
            "P 0 87 90 90 90 90 270 270 270 270 0 270 270 0 90"
        ), accent = Limb.ARM
    ),
    "side_lying_leg_raise" to ExerciseFigure(
        listOf(
            "P 0 9 352 352 141 276 187 181 177 177 177 181 181 181 14",
            "P 0 9 352 352 141 276 187 181 148 148 148 181 181 181 14"
        ), accent = Limb.LEG
    ),
    "supine_knee_hug" to ExerciseFigure(
        listOf(
            "P 0 9 150 150 150 150 184 180 92 165 165 131 244 180 2",
            "P 0 9 102 185 102 185 184 180 58 150 150 131 244 180 2"
        ), accent = Limb.LEG
    ),
    "step_jacks" to ExerciseFigure(
        listOf(
            "P -10 84 125 110 55 70 270 270 253 253 200 292 272 340 90",
            "P 0 86 250 262 -70 -82 270 270 264 264 200 276 276 340 90",
            "P 10 84 125 110 55 70 270 270 248 268 200 287 287 340 90"
        ), stepMs = 700
    ),
    "high_knee_march" to ExerciseFigure(
        listOf(
            "P 0 87 235 325 305 35 270 270 352 266 350 270 270 0 90",
            "P 0 87 270 360 270 0 270 270 270 270 360 270 270 0 90",
            "P 0 87 305 395 235 -35 270 270 270 270 360 352 266 -10 90"
        ), stepMs = 450
    ),
    "heel_kicks" to ExerciseFigure(
        listOf(
            "P 0 87 235 325 305 35 270 270 266 150 240 270 270 0 90",
            "P 0 87 270 360 270 0 270 270 270 270 360 270 270 0 90",
            "P 0 87 305 395 235 -35 270 270 270 270 360 266 150 -120 90"
        ), stepMs = 350
    ),
    "air_squats" to ExerciseFigure(
        listOf(
            "P 0 87 275 275 275 275 270 270 270 270 0 270 270 0 90",
            "P -10 75 322 322 322 322 260 258 308 248 0 308 248 0 79",
            "P -22 50 365 365 365 365 249 243 347 243 0 347 243 0 66"
        ), stepMs = 600
    ),
    "shadow_boxing" to ExerciseFigure(
        listOf(
            "P 0 82 4 2 290 75 266 266 298 266 0 274 242 0 90",
            "P 0 82 -70 75 290 75 269 269 298 266 0 274 242 0 93",
            "P 0 82 -70 75 364 2 266 266 298 266 0 274 242 0 90"
        ), accent = Limb.ARM, stepMs = 350
    ),
    "planche_lean" to ExerciseFigure(
        listOf(
            "H 0 0 266 266 266 266 201 201 201 201 285 201 201 285 21",
            "H 0 0 250 250 250 250 199 199 199 199 285 199 199 285 19"
        ), accent = Limb.ARM
    ),
    "easy_pushups" to ExerciseFigure(
        listOf(
            "H 0 0 256 277 256 277 200 200 200 200 285 200 200 285 20",
            "H 0 0 181 308 181 308 186 186 186 186 285 186 186 285 6"
        ), accent = Limb.ARM, stepMs = 1000
    ),
    "planche_lean_hold" to ExerciseFigure(
        listOf(
            "H 0 0 253 253 253 253 200 200 200 200 285 200 200 285 20",
            "H 0 0 250 250 250 250 199 199 199 199 285 199 199 285 19"
        ), accent = Limb.ARM
    ),
    "band_row" to ExerciseFigure(
        listOf(
            "P 0 6 338 338 338 338 264 264 21 341 80 21 341 80 84",
            "P 0 6 238 352 238 352 272 272 21 341 80 21 341 80 92"
        ), accent = Limb.ARM, band = Limb.LEG
    ),
    "band_pulldown" to ExerciseFigure(
        listOf(
            "P 0 86 114 98 66 82 270 270 262 262 200 278 278 340 90",
            "P 0 86 218 172 -38 8 270 270 262 262 200 278 278 340 90"
        ), accent = Limb.ARM, band = Limb.ARM
    )
)
